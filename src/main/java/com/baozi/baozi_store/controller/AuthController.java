package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.LoginRequest;
import com.baozi.baozi_store.dto.LoginResponse;
import com.baozi.baozi_store.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    /** Autenticacao Retorna 200 + dados/token ou 401 se credenciais invalidas */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.autenticar(req);
    }
}