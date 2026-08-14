package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.TipoPromocao;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PromocaoResponse(
        Long id,
        String descricao,
        TipoPromocao tipo,
        BigDecimal valor,
        Long categoriaId,
        String categoriaNome,
        LocalDate inicio,
        LocalDate fim,
        boolean ativo
) { }