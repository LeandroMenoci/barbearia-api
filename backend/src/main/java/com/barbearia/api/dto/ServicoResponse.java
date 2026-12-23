package com.barbearia.api.dto;

import java.math.BigDecimal;

// Dados de saída devolvidos pela api
public record ServicoResponse(
        Long id,
        String nome,
        BigDecimal preco,
        Integer duracaoMinutos
) {
}
