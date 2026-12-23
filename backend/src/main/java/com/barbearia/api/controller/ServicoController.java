package com.barbearia.api.controller;

import com.barbearia.api.dto.ServicoRequest;
import com.barbearia.api.dto.ServicoResponse;
import com.barbearia.api.service.ServicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService service;

    // GET /servicos: lista todos
    @GetMapping
    public List<ServicoResponse> listar() {
        return service.listar();
    }

    // GET /servicos/{id}: busca um
    @GetMapping("/{id}")
    public ServicoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // POST /servicos: cria (201)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoResponse criar(@RequestBody @Valid ServicoRequest dados) {
        return service.criar(dados);
    }

    // PUT /servicos/{id}: atualiza
    @PutMapping("/{id}")
    public ServicoResponse atualizar(@PathVariable Long id, @RequestBody @Valid ServicoRequest dados) {
        return service.atualizar(id, dados);
    }

    // DELETE /servicos/{id}: remove(204)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
