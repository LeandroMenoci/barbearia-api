package com.barbearia.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// @RestControllerAdvice: intercepta exceções lançadas em QUALQUER controller
// e permite devolver uma resposta personalizada para cada tipo.
@RestControllerAdvice
public class GlobalExceptionHandler {

    //Registro não encontrado ->
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException ex){
        var erro = new ErroResposta(404, ex.getMessage(), null, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    //Conflito de dados -> 409
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResposta> tratarConflito(ConflitoException ex){
        var erro = new ErroResposta(409, ex.getMessage(), null, LocalDateTime.now());
        return  ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    // Falha nas validações (@NotBlank, @Email...) -> 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex){
        Map<String, String> campos = new HashMap<>();
        // Monta um mapa "campo -> mensagem de erro"
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.put(e.getField(), e.getDefaultMessage()));

        var erro = new ErroResposta(400, "Dados inválidos", campos, LocalDateTime.now());
        return ResponseEntity.badRequest().body(erro);
    }

    // Regra de negócio violada -> 422 Unprocessable Entity
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResposta> tratarRegraNegocio(RegraNegocioException ex) {
        var erro = new ErroResposta(422, ex.getMessage(), null, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(erro);
    }
}
