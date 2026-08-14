package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "status e obrigatorio") StatusPedido status
) { }