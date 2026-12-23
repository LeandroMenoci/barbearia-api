package com.barbearia.api.exception;

import java.time.LocalDateTime;
import java.util.Map;

// Formato padrão de TODA resposta de erro da API.
// O front pode contar com sempre receber esta estrutura.
public record ErroResposta(
        int status,
        String mensagem,
        Map<String,String> campos,
        LocalDateTime timestamp
) {
}
