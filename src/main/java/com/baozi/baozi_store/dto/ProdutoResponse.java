package com.baozi.baozi_store.dto;

import java.math.BigDecimal;

/** Dados que a API DEVOLVE sobre um produto (categoria achatada para leitura facil)*/
public record ProdutoResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        Long categoriaId,
        String categoriaNome,
        boolean ativo
) { }
