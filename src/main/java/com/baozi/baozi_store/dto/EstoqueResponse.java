package com.baozi.baozi_store.dto;

public record EstoqueResponse(
        Long id,
        Long unidadeId,
        String unidadeNome,
        Long produtoId,
        String produtoNome,
        int quantidade
) { }
