package com.baozi.baozi_store.auth;

import com.baozi.baozi_store.model.Perfil;
import com.baozi.baozi_store.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;


@Component
public class TokenStore {

    public record Sessao(Long usuarioId, String nome, String email, Perfil perfil) { }

    private final Map<String, Sessao> tokens = new ConcurrentHashMap<>();

    public String gerar(Usuario u) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, new Sessao(u.getId(), u.getNome(), u.getEmail(), u.getPerfil()));
        return token;
    }

    public Optional<Sessao> validar(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(tokens.get(token));
    }
}