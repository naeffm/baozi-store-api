package com.baozi.baozi_store.dto;

import com.baozi.baozi_store.model.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** cadastro de usuario, a senha chega em texto e vira hash no service*/
public record UsuarioRequest(
        @NotBlank(message = "nome e obrigatorio") String nome,
        @NotBlank(message = "email e obrigatorio")
        @Email(message = "email invalido") String email,
        @NotBlank(message = "senha e obrigatoria")
        @Size(min = 6, message = "senha deve ter ao menos 6 caracteres") String senha,
        Perfil perfil
) { }