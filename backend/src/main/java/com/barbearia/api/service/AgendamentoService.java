package com.barbearia.api.service;

import com.barbearia.api.dto.AgendamentoRequest;
import com.barbearia.api.dto.AgendamentoResponse;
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
import java.util.List;

@Service
@RequiredArgsConstructor // injeta todos os campos "final" pelo construtor
public class AgendamentoService {

    //Um service PODE usar vários repositories. O que não pode é um Controller fazer isso.
    private final AgendamentoRepository repository;
    private final ClienteRepository clienteRepository;
    private final BarbeiroRepository barbeiroRepository;
    private final ServicoRepository servicoRepository;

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
        if (repository.existeConflitoBarbeiro(barbeiro.getId(), inicio, fim, StatusAgendamento.AGENDADO)) {
            throw new ConflitoException("O barbeiro já possui um agendamento neste horário");
        }

        // 5) Regra: o cliente também não pode estar em dois lugares ao mesmo tempo
        if (repository.existeConflitoCliente(cliente.getId(), inicio, fim, StatusAgendamento.AGENDADO)) {
            throw new ConflitoException("O cliente já possui um agedamento neste horário");
        }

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
}
