package com.baozi.baozi_store.dto;

import jakarta.validation.constraints.NotBlank;

/** dados que o cliente ENVIA para criar/atualizar uma categoria */
public record CategoriaRequest(
        @NotBlank(message = "nome e obrigatorio") String nome
) { }
