package com.barbearia.api.controller;


import com.barbearia.api.dto.BarbeiroRequest;
import com.barbearia.api.dto.BarbeiroResponse;
import com.barbearia.api.service.BarbeiroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/barbeiros")
@RequiredArgsConstructor
public class BarbeiroController {

    private final BarbeiroService service;

    // GET /barbeiros: lista os ativos
    @GetMapping
    public List<BarbeiroResponse> listar() {
        return service.listar();
    }

    // GET /barbeiros/{id}: busca um ativo
    @GetMapping("/{id}")
    public BarbeiroResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // POST /barbeiros: cria (201)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BarbeiroResponse criar(@RequestBody @Valid BarbeiroRequest dados) {
        return service.criar(dados);
    }

    // PUT /barbeiros/{id}: atualiza
    @PutMapping("/{id}")
    public BarbeiroResponse atualizar(@PathVariable Long id, @RequestBody @Valid BarbeiroRequest dados) {
        return service.atualizar(id, dados);
    }

    // DELETE /barbeiros/{id}: desativa(204)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
