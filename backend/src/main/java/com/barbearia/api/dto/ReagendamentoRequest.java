package com.barbearia.api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// DTO de ENTRADA para reagendar: apenas o novo horário de início
public record ReagendamentoRequest(
        @NotNull(message = "A nova data e hora de início são obrigatórias")
        @Future(message = "O horário deve ser no futuro")
        LocalDateTime dataHoraInicio
) {
}
