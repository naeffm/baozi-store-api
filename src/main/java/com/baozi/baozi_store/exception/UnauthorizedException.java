package com.baozi.baozi_store.exception;

/** lancadaquando as credenciais sao invalida vira HTTP 401 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String mensagem) {
        super(mensagem);
    }
}