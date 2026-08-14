package com.baozi.baozi_store.exception;

/** lancada quando um recurso solicitado nao existe, vira HTTP 404 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }

    public ResourceNotFoundException(String recurso, Long id) {
        super(recurso + " nao encontrado(a) para o id " + id);
    }
}
