package com.baozi.baozi_store.dto;

import java.time.Instant;

public record FidelidadeResponse(
        Long id,
        Long usuarioId,
        String usuarioNome,
        int pontos,
        boolean consentimento,
        Instant atualizadoEm
) { }