package com.barbearia.api.dto;

// Só devolvemos barbeiros ativos, então "ativo" não precisa aparecer
public record BarbeiroResponse(
        Long id,
        String nome
) {
}
