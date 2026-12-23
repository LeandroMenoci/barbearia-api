package com.barbearia.api.dto;

import com.barbearia.api.model.StatusAgendamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO de SAÍDA: tudo que a tela de agendamentos precisa exibir
public record AgendamentoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        Long barbeiroId,
        String barbeiroNome,
        Long servicoId,
        String servicoNome,
        BigDecimal preco,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        StatusAgendamento status
) {
}
