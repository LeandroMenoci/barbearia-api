package com.barbearia.api.exception;

// Lançada quando um registro buscado não existe. Vai virar HTTP 404.
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem){
        super(mensagem);
    }
}
