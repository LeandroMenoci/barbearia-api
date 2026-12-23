package com.barbearia.api.exception;
// Lançada quando a operação conflita com dados existentes (ex.: e-mail repetido).
// Vai virar HTTP 409.
public class ConflitoException extends RuntimeException{
    public ConflitoException(String mensagem){
        super(mensagem);
    }
}
