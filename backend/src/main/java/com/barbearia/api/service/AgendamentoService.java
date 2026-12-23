package com.barbearia.api.service;

import com.barbearia.api.dto.AgendamentoRequest;
import com.barbearia.api.dto.AgendamentoResponse;
import com.barbearia.api.dto.ReagendamentoRequest;
import com.barbearia.api.exception.ConflitoException;
import com.barbearia.api.exception.RecursoNaoEncontradoException;
import com.barbearia.api.exception.RegraNegocioException;
import com.barbearia.api.model.*;
import com.barbearia.api.repository.AgendamentoRepository;
import com.barbearia.api.repository.BarbeiroRepository;
import com.barbearia.api.repository.ClienteRepository;
import com.barbearia.api.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor // injeta todos os campos "final" pelo construtor
public class AgendamentoService {

    //Um service PODE usar vários repositories. O que não pode é um Controller fazer isso.
    private final AgendamentoRepository repository;
    private final ClienteRepository clienteRepository;
    private final BarbeiroRepository barbeiroRepository;
    private final ServicoRepository servicoRepository;

    // Horário de funcionamento da barbearia
    // "static final"= constante da classe, não muda e não pertence a nenhuma instancia
    private static final LocalTime ABERTURA = LocalTime.of(9,0);
    private static final LocalTime FECHAMENTO = LocalTime.of(19,0);

    // Usado ao CRIAR um agendamento, quando ainda não existe nenhum id para ignorar
    // Nenhum registyro real tem id -1, então a condição "id <> -1" sempre passa
    private static final Long NENHUM_AGENDAMENTO = -1L;

    // Cria um agendamento aplicando todas as regras de negócio
    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest dados) {

        // 1) Garante que tudo que foi referenciado existe (senão -> 404)
        Cliente cliente = clienteRepository.findById(dados.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + dados.clienteId()));
        Barbeiro barbeiro = barbeiroRepository.findById(dados.barbeiroId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Barbeiro não encontrado: " +  dados.barbeiroId()));
        Servico servico = servicoRepository.findById(dados.servicoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado: " + dados.servicoId()));

        // 2) Regra: não se agenda com barbeiro inativo
        if(!barbeiro.isAtivo()) {
            throw new RegraNegocioException("Este barbeiro não está disponível");
        }

        // 3) O servidor calcula o fim: ínicio + duração do serviço
        //    Nunca confie num horário de término enviado pelo front
        LocalDateTime inicio = dados.dataHoraInicio();
        LocalDateTime fim = inicio.plusMinutes(servico.getDuracaoMinutos());

        // 4) Regra: o barbeiro não pode ter dois atendimentos sobrepostos
        validarHorarioFuncionamento(inicio, fim);

        // 5) Regra: o cliente também não pode estar em dois lugares ao mesmo tempo
        validarConflitos(cliente.getId(), barbeiro.getId(), inicio, fim, NENHUM_AGENDAMENTO);

        // 6) Tudo certo: monta a entidade e salva
        Agendamento agendamento = new  Agendamento();
        agendamento.setCliente(cliente);
        agendamento.setBarbeiro(barbeiro);
        agendamento.setServico(servico);
        agendamento.setDataHoraInicio(inicio);
        agendamento.setDataHoraFim(fim);
        // o status já nasce como AGENDADO (valor padrão da entidade)

        return paraResponse(repository.save(agendamento));
    }

    // Muda o horário de um agendamento existente
    @Transactional
    public AgendamentoResponse reagendar(Long id, ReagendamentoRequest dados) {
        Agendamento agendamento = buscarEntidade(id);

        // Só se reagenda quem ainda está AGENDADO (cancelado/concluido é "final")
        exigirAgendado(agendamento);

        // Se o barbeiro foi desativado depois do agendamento original, não faz sentido manter
        if (!agendamento.getBarbeiro().isAtivo()) {
            throw new RegraNegocioException("Este barbeiro não está mais disponível");
        }

        // O fim é recalculado com a duração do serviço, igual na criação
        LocalDateTime inicio = dados.dataHoraInicio();
        LocalDateTime fim = inicio.plusMinutes(agendamento.getServico().getDuracaoMinutos());

        // Mesmas regras da criação
        validarHorarioFuncionamento(inicio, fim);
        // ... mas ignorando o PRÓPRIO agendamento, para ele não conflitar consigo mesmo
        validarConflitos(agendamento.getCliente().getId(), agendamento.getBarbeiro().getId(), inicio, fim, agendamento.getId());

        // só alteramos a entidade DEPOIS de validar tudo.
        // Sem save(): o Hibernate grava sozinho ao final da transação
        agendamento.setDataHoraInicio(inicio);
        agendamento.setDataHoraFim(fim);

        return paraResponse(agendamento);
    }

    // Lista todos os agendamentos (usa a consulta com JOIN FETCH)
    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listar() {
        return repository.listarTodos().stream()
                .map(this::paraResponse)
                .toList();
    }

    // Buscar um agendamento pelo id
    @Transactional(readOnly = true)
    public AgendamentoResponse buscarPorId(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    // Cancela um agendamento. Só é possível se ele ainda estiver AGENDADO
    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        Agendamento agendamento = buscarEntidade(id);
        exigirAgendado(agendamento);
        agendamento.setStatus(StatusAgendamento.CANCELADO);
        return paraResponse(agendamento);
    }

    // Marca um agendamento como concluido (o atendimento foi realizado)
    @Transactional
    public AgendamentoResponse concluir(Long id) {
        Agendamento agendamento = buscarEntidade(id);
        exigirAgendado(agendamento);

        // Não dá para concluir um atendimento que ainda nem começou
        // LocalDateTime.now() devolve a data/hora atual do servidor
        if (LocalDateTime.now().isBefore(agendamento.getDataHoraInicio())) {
            throw new RegraNegocioException("Não é possível concluir um atendimento que ainda não começou");
        }

        agendamento.setStatus(StatusAgendamento.CONCLUIDO);
        return paraResponse(agendamento);
    }

    //  ------- Métodos auxiliares -----

    private Agendamento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado: " + id));
    }

    // Garante que só agendamentos em andamento possam mudar de estado
    // Um agendamento CANCELADO ou CONCLUIDO é "final"
    private void exigirAgendado(Agendamento agendamento) {
        if(agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw  new RegraNegocioException(
                    "Apenas agendamentos com status AGENDADO podem ser alterados (atual: "
                        + agendamento.getStatus() + ")"
            );
        }
    }

    // Converte a entidade em DTO. Acessar cliente/barbeiro/servico (LAZY) aqui só funciona
    // porque estamos DENTRO do service, com a transação/sessão do banco ainda aberta
    private AgendamentoResponse paraResponse(Agendamento a) {
        return new AgendamentoResponse(
                a.getId(),
                a.getCliente().getId(),
                a.getCliente().getNome(),
                a.getBarbeiro().getId(),
                a.getBarbeiro().getNome(),
                a.getServico().getId(),
                a.getServico().getNome(),
                a.getServico().getPreco(),
                a.getDataHoraInicio(),
                a.getDataHoraFim(),
                a.getStatus()
        );
    }

    // Garante que o atendimento começa e termina dentro do expediente
    private void validarHorarioFuncionamento(LocalDateTime inicio, LocalDateTime fim) {
        boolean comecaAntesDeAbrir = inicio.toLocalTime().isBefore(ABERTURA);
        boolean terminaDepoisDeFechar = fim.toLocalTime().isAfter(FECHAMENTO);
        // Se o fim cai em outro dia, o atendimento atravessou a meia-noite
        boolean viraODia = !fim.toLocalDate().equals(inicio.toLocalDate());

        if (comecaAntesDeAbrir || terminaDepoisDeFechar || viraODia) {
            throw new RegraNegocioException(
                    "Fora do horário de funcionamento (" + ABERTURA + " às "  + FECHAMENTO + ")"
            );
        }
    }

    // Verifica os dois conflitos possíveis (barbeiro e cliente)
    // "idIgnorado" é o agendamento que não deve contar como conflito
    private void validarConflitos(Long clienteId, Long barbeiroId, LocalDateTime inicio, LocalDateTime fim, Long idIgnorado) {
        if (repository.existeConflitoBarbeiro(barbeiroId, inicio, fim, StatusAgendamento.AGENDADO, idIgnorado)){
            throw new ConflitoException("O barbeiro já possui um agendamento neste horário");
        }

        if (repository.existeConflitoCliente(clienteId, inicio, fim, StatusAgendamento.AGENDADO, idIgnorado)){
            throw new ConflitoException("O cliente já possui um agendamento neste horário");
        }
    }
}
