package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.TipoPromocao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PromocaoRequest(
        @NotBlank(message = "descricao e obrigatoria") String descricao,
        @NotNull(message = "tipo e obrigatorio") TipoPromocao tipo,
        @NotNull(message = "valor e obrigatorio")
        @Positive(message = "valor deve ser maior que zero") BigDecimal valor,
        Long categoriaId,
        @NotNull(message = "inicio e obrigatorio") LocalDate inicio,
        @NotNull(message = "fim e obrigatorio") LocalDate fim,
        Boolean ativo
) { }