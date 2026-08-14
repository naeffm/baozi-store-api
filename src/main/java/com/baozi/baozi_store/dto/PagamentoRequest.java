package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.MetodoPagamento;
import jakarta.validation.constraints.NotNull;

public record PagamentoRequest(
        @NotNull(message = "pedidoId e obrigatorio") Long pedidoId,
        @NotNull(message = "metodo e obrigatorio") MetodoPagamento metodo,
        Boolean simularRecusa
) { }