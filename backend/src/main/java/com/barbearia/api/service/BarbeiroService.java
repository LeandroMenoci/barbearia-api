package com.barbearia.api.service;


import com.barbearia.api.dto.BarbeiroRequest;
import com.barbearia.api.dto.BarbeiroResponse;
import com.barbearia.api.exception.RecursoNaoEncontradoException;
import com.barbearia.api.model.Barbeiro;
import com.barbearia.api.repository.BarbeiroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BarbeiroService {

    private final BarbeiroRepository repository;

    // Lista somente os barbeiros ativos
    @Transactional(readOnly = true)
    public List<BarbeiroResponse> listar() {
        return repository.findByAtivoTrue().stream().map(this::paraResponse).toList();
    }

    // Busca um barbeiro ativo (404 se não existir ou estiver inativo)
    @Transactional(readOnly = true)
    public BarbeiroResponse buscarPorId(Long id) {
        return paraResponse(buscarAtivo(id));
    }

    // Cria um barbeiro, que já nasce ativo.
    @Transactional
    public BarbeiroResponse criar(BarbeiroRequest dados) {
        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setNome(dados.nome());
        barbeiro.setAtivo(true);
        return paraResponse(repository.save(barbeiro));
    }

    // Atualiza o nome de um barbeiro ativo
    @Transactional
    public BarbeiroResponse atualizar(Long id, BarbeiroRequest dados) {
        Barbeiro barbeiro = buscarAtivo(id);
        barbeiro.setNome(dados.nome());
        return paraResponse(barbeiro);
    }

    // Exclusão lógica: apena marca como inativo, sem apagar a linha
    @Transactional
    public void deletar(Long id) {
        buscarAtivo(id).setAtivo(false);
    }



    // --------- Métodos complementares ----------

    // Busca a entidade ativa ou lança 404
    private Barbeiro buscarAtivo(Long id) {
        return repository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Barbeiro não encontrado: " + id));
    }

    // Converte entidade em DTO de saída
    private BarbeiroResponse paraResponse(Barbeiro b) {
        return new BarbeiroResponse(b.getId(), b.getNome());
    }
}
