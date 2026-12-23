package com.barbearia.api.dto;

public record ClienteResponse(
        Long id,
        String nome,
        String email,
        String telefone
) {
}
