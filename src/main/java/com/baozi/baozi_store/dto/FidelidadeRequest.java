package com.baozi.baozi_store.dto;

import jakarta.validation.constraints.NotNull;

/** adesao ao programa de fidelidade (com consentimento LGPD explicito). */
public record FidelidadeRequest(
        @NotNull(message = "usuarioId e obrigatorio") Long usuarioId,
        @NotNull(message = "consentimento e obrigatorio") Boolean consentimento
) { }