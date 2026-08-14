package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.Perfil;
import java.time.Instant;

/** Resposta de usuario. NOTE: nunca inclui senha nem hash (LGPD). */
public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        boolean ativo,
        Instant criadoEm
) { }