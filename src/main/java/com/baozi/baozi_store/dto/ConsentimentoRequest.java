package com.baozi.baozi_store.dto;

import jakarta.validation.constraints.NotNull;

/** atualizacao do consentimento LGPD (conceder ou revogar) */
public record ConsentimentoRequest(
        @NotNull(message = "consentimento e obrigatorio") Boolean consentimento
) { }