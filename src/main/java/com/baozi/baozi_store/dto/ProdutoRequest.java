package com.baozi.baozi_store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;


public record ProdutoRequest(
        @NotBlank(message = "nome e obrigatorio") String nome,
        String descricao,
        @NotNull(message = "preco e obrigatorio")
        @Positive(message = "preco deve ser maior que zero") BigDecimal preco,
        @NotNull(message = "categoriaId e obrigatorio") Long categoriaId,
        Boolean ativo
) { }
