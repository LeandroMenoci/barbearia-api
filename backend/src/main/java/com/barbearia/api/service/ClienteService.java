package com.barbearia.api.service;


import com.barbearia.api.dto.ClienteRequest;
import com.barbearia.api.dto.ClienteResponse;
import com.barbearia.api.exception.ConflitoException;
import com.barbearia.api.exception.RecursoNaoEncontradoException;
import com.barbearia.api.model.Cliente;
import com.barbearia.api.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Marca a classe como componente de regra de negócio
// Lombok: cria um construtor com os campos "final".
// O Spring usa esse construtor para INJETAR o repository
// (injeção de dependência: você não faz "new ClienteRepository()").
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;

    // Lista todos os clientes, já convertidos para DTO de saída
    // readOnly = true: avisa o banco que é só leitura
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll().stream()
                .map(this::paraResponse)
                .toList();
    }

    // Busca um cliente pelo id ou lança 404 se não existir.
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id){
        return paraResponse(buscarEntidade(id));
    }

    // Cria um novo cliente, garantindo que o e-mail seja único.
    @Transactional // Se algo falhar no meio, tudo é desfeito (rollback)
    public ClienteResponse criar(ClienteRequest dados) {
        if(repository.existsByEmail(dados.email())) {
            throw new ConflitoException("Já existe um cliente com este e-mail");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(dados.nome());
        cliente.setEmail(dados.email());
        cliente.setTelefone(dados.telefone());

        return paraResponse(repository.save(cliente)); // save() devolve a entidade com o id gerado
    }

    // Atualiza um cliente existente.
    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest dados) {
        Cliente cliente = buscarEntidade(id);

        // O e-mail pode continuar o mesmo, mas não pode ser de OUTRO cliente.
        if(repository.existsByEmailAndIdNot(dados.email(), id)) {
            throw new ConflitoException("Já existe outro cliente com este e-mail");
        }

        cliente.setNome(dados.nome());
        cliente.setEmail(dados.email());
        cliente.setTelefone(dados.telefone());

        // Não precisa chamar save(): dentro de @Transactional o Hibernate detecta
        // a alteração na entidade e grava sozinho ao final do método.
        return paraResponse(cliente);
    }

    // Remove um cliente.
    @Transactional
    public void deletar(Long id) {
        Cliente cliente = buscarEntidade(id);
        repository.delete(cliente);
    }


    // --- Métodos auxiliares privados ---

    // Busca a entidade ou lança exceção. Reaproveitado por vários métodos acima.
    private Cliente buscarEntidade(Long id){
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));
    }

    // Converte entidade → DTO de saída (o "mapper" manual).
    private ClienteResponse paraResponse(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNome(), c.getEmail(), c.getTelefone());
    }

}
