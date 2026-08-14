package com.baozi.baozi_store.service;

import com.baozi.baozi_store.auth.TokenStore;
import com.baozi.baozi_store.dto.*;
import com.baozi.baozi_store.exception.BusinessException;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.exception.UnauthorizedException;
import com.baozi.baozi_store.model.Perfil;
import com.baozi.baozi_store.model.Usuario;
import com.baozi.baozi_store.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final TokenStore tokenStore;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder, TokenStore tokenStore) {
        this.repository = repository;
        this.encoder = encoder;
        this.tokenStore = tokenStore;
    }

    @Transactional
    public UsuarioResponse registrar(UsuarioRequest req) {
        if (repository.existsByEmailIgnoreCase(req.email())) {
            throw new BusinessException("Email ja cadastrado: " + req.email());
        }
        Usuario u = new Usuario();
        u.setNome(req.nome());
        u.setEmail(req.email());
        u.setSenhaHash(encoder.encode(req.senha())); // <-- hash BCrypt
        u.setPerfil(req.perfil() == null ? Perfil.CLIENTE : req.perfil());
        u.setAtivo(true);
        return toResponse(repository.save(u));
    }

    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest req) {
        Usuario u = repository.findByEmailIgnoreCase(req.email())
                .orElseThrow(() -> new UnauthorizedException("Email ou senha invalidos"));
        if (!u.isAtivo()) {
            throw new UnauthorizedException("Usuario inativo");
        }
        if (!encoder.matches(req.senha(), u.getSenhaHash())) {
            throw new UnauthorizedException("Email ou senha invalidos");
        }
        String token = tokenStore.gerar(u); // token real, guardado e validado nas proximas requisicoes
        return new LoginResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(), token,
                "Login efetuado com sucesso");
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario", id);
        }
        repository.deleteById(id);
    }

    Usuario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(),
                u.getPerfil(), u.isAtivo(), u.getCriadoEm());
    }
}