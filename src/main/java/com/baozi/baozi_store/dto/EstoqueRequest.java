package com.baozi.baozi_store.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record EstoqueRequest(
        @NotNull(message = "unidadeId e obrigatorio") Long unidadeId,
        @NotNull(message = "produtoId e obrigatorio") Long produtoId,
        @NotNull(message = "quantidade e obrigatoria")
        @PositiveOrZero(message = "quantidade nao pode ser negativa") Integer quantidade
) { }
