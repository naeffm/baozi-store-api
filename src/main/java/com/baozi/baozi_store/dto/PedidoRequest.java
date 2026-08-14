package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.CanalPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PedidoRequest(
        @NotNull(message = "usuarioId e obrigatorio") Long usuarioId,
        @NotNull(message = "unidadeId e obrigatorio") Long unidadeId,
        @NotNull(message = "canal e obrigatorio") CanalPedido canal,
        @NotEmpty(message = "o pedido precisa de ao menos um item")
        @Valid List<ItemPedidoRequest> itens
) { }