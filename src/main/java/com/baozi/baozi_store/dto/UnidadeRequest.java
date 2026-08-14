package com.baozi.baozi_store.dto;

import jakarta.validation.constraints.NotBlank;

public record UnidadeRequest(
        @NotBlank(message = "nome e obrigatorio") String nome,
        String endereco,
        Boolean ativo
) { }
