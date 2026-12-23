package com.barbearia.api.controller;


import com.barbearia.api.dto.AgendamentoRequest;
import com.barbearia.api.dto.AgendamentoResponse;
import com.barbearia.api.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService service;

    // GET /agendamentos -> lista todos, ordenados por horário
    @GetMapping
    public List<AgendamentoResponse> listar() {
        return service.listar();
    }

    // GET /agendamentos/5 -> busca um
    @GetMapping("/{id}")
    public AgendamentoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // POST /agendametnos -> cria (201 Created)
    @PostMapping
    public ResponseEntity<AgendamentoResponse> criar(@RequestBody @Valid AgendamentoRequest dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dados));
    }

    // PATCH /agendamentos/5/cancelar -> muda o status para CANCELADO
    @PatchMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    // PATCH /agendamentos/5/concluir -> muda o status para CONCLUIDO
    @PatchMapping("/{id}/concluir")
    public AgendamentoResponse concluir(@PathVariable Long id) {
        return service.concluir(id);
    }
}
