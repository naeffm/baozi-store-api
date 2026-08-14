package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.Perfil;

public record LoginResponse(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        String token,
        String mensagem
) { }