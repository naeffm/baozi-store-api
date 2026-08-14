package com.baozi.baozi_store.dto;

import java.math.BigDecimal;

/** um item do cardapio de uma unidade produto disponivel + quanto tem em estoque */
public record CardapioItemResponse(
        Long produtoId,
        String nome,
        String descricao,
        BigDecimal preco,
        String categoriaNome,
        int quantidadeDisponivel
) { }
