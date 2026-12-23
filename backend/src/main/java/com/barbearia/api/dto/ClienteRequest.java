package com.barbearia.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO de ENTRADA: o que o front envia para criar/atualizar um cliente.
// As anotações validam os dados ANTES de chegarem ao Service.
public record ClienteRequest(@NotBlank(message = "O nome é obrigatório")
                             @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
                             String nome,

                             @NotBlank(message = "O e-mail é obrigatório")
                             @Email(message = "E-mail inválido")
                             @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
                             String email,

                             @Size(max = 20, message = "O telefone ter no máximo 20 caracteres")
                             String telefone) {
}
