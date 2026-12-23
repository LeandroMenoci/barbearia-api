package com.barbearia.api.service;

import com.barbearia.api.dto.ServicoRequest;
import com.barbearia.api.dto.ServicoResponse;
import com.barbearia.api.exception.RecursoNaoEncontradoException;
import com.barbearia.api.model.Servico;
import com.barbearia.api.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository repository;

    // Lista todos os serviços
    @Transactional(readOnly = true)
    public List<ServicoResponse> listar() {
        return repository.findAll().stream().map(this::paraResponse).toList();
    }

    // Busca um serviço pelo id (404 se não existir)
    @Transactional(readOnly = true)
    public ServicoResponse buscarPorId(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    // Cria um serviço novo
    @Transactional
    public ServicoResponse criar(ServicoRequest dados) {
        Servico servico = new Servico();
        preencher(servico, dados);
        return paraResponse(repository.save(servico));
    }

    // Atualiza um serviço. O hibernate grava sozinho ao fim da transação
    @Transactional
    public ServicoResponse atualizar(Long id, ServicoRequest dados) {
        Servico servico = buscarEntidade(id);
        preencher(servico, dados);
        return paraResponse(servico);
    }

    // Remove o serviço do banco
    @Transactional
    public void deletar(Long id) {
        repository.delete(buscarEntidade(id));
    }

    // --------- Métodos auxiliares -----------

    // Copia os dados do DTO para entidade
    private void preencher(Servico servico, ServicoRequest dados) {
        servico.setNome(dados.nome());
        servico.setPreco(dados.preco());
        servico.setDuracaoMinutos(dados.duracaoMinutos());
    }

    // Busca a entidade ou lança 404
    private Servico buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado: " + id));
    }

    // Converte entidade em DTO de saída.
    private ServicoResponse paraResponse(Servico s) {
        return new ServicoResponse(s.getId(), s.getNome(), s.getPreco(), s.getDuracaoMinutos());
    }

}
