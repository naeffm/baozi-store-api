package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.MetodoPagamento;
import com.baozi.baozi_store.model.StatusPagamento;
import java.math.BigDecimal;
import java.time.Instant;

public record PagamentoResponse(
        Long id,
        Long pedidoId,
        MetodoPagamento metodo,
        StatusPagamento status,
        BigDecimal valor,
        String referencia,
        Instant criadoEm
) { }