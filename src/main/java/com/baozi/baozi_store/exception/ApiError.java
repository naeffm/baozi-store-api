package com.baozi.baozi_store.exception;

import java.time.Instant;
import java.util.Map;

/** corpo padronizado de resposta de erro da API */
public record ApiError(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        Map<String, String> camposInvalidos
) {
    public ApiError(int status, String erro, String mensagem, String caminho) {
        this(Instant.now(), status, erro, mensagem, caminho, null);
    }
}
