package com.barbearia.api.controller;

import com.barbearia.api.dto.ClienteRequest;
import com.barbearia.api.dto.ClienteResponse;
import com.barbearia.api.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController                 // Esta classe responde requisições HTTP e devolve JSON
@RequestMapping("/clientes")    // Prefixo de todas as rotas desta classe
@RequiredArgsConstructor        // Injeta o service pelo construtor
public class ClienteController {

    private final ClienteService service;

    // GET /clientes -> lista todos
    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listar();
    }

    // GET /cliente/5 -> busca um específico
    // @PathVariable pega o "5: da URL
    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // POST /clientes → cria.
    // @RequestBody converte o JSON recebido em ClienteRequest.
    // @Valid dispara as validações (@NotBlank, @Email...) ANTES de entrar no método.
    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@RequestBody @Valid ClienteRequest dados) {
        // 201 Created é o status correto para "criado com sucesso"
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dados));
    }

    // PUT /clientes/5 → atualiza
    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @RequestBody @Valid ClienteRequest dados) {
        return service.atualizar(id, dados);
    }

    // DELETE /clientes/5 → remove
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
