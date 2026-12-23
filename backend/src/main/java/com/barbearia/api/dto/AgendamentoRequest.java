package com.barbearia.api.dto;


import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// DTO de ENTRADA para criar um agendamento
// O front informa QUEM, COM QUEM, O QUÊ e QUANDO começa
// O horário de término e o status são definidos pelo servidor
public record AgendamentoRequest(

        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @NotNull(message = "O barbeiro é obrigatório")
        Long barbeiroId,

        @NotNull(message = "O serviço é obrigatório")
        Long servicoId,

        @NotNull(message = "A data e hora de início são obrigatórias")
        @Future(message = "O horário deve ser no futuro") // rejeita data/horas passadas
        LocalDateTime dataHoraInicio
) {
}
