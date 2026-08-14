package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.CanalPedido;
import com.baozi.baozi_store.model.StatusPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long usuarioId,
        String usuarioNome,
        Long unidadeId,
        String unidadeNome,
        CanalPedido canal,
        StatusPedido status,
        BigDecimal total,
        Instant criadoEm,
        List<ItemPedidoResponse> itens
) { }