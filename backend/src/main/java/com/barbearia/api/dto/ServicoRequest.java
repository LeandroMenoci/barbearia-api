package com.barbearia.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Dados de ENTRADA para criar ou atualizar um serviço
public record ServicoRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        // BigDecimal é o tipo certo para dinheiro
        @NotNull(message = "O preço é obrigatório")
        @Positive(message = "O preço deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Preço inválido (máximo 2 casas decimais)")
        BigDecimal preco,

        // Integer para o @NotNull detectar o campo ausente
        @NotNull(message = "A duração é obrigatória")
        @Positive(message = "A duração deve ser maior que zero")
        Integer duracaoMinutos
) {
}
