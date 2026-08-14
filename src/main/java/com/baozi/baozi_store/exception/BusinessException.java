package com.baozi.baozi_store.exception;

/** lancada quando uma regra de negocio e violada e vira HTTP 409 */
public class BusinessException extends RuntimeException {
    public BusinessException(String mensagem) {
        super(mensagem);
    }
}
