package com.baozi.baozi_store.auth;

import com.baozi.baozi_store.exception.ApiError;
import com.baozi.baozi_store.model.Perfil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;


@Component
public class AuthInterceptor implements HandlerInterceptor {

    // ObjectMapper proprio (o bean auto-configurado nao esta disponivel para injecao no Boot 4)
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final TokenStore tokenStore;

    public AuthInterceptor(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        String metodo = req.getMethod();
        String path = req.getRequestURI();

        if (isPublico(metodo, path)) {
            return true;
        }

        String token = extrairToken(req);
        Optional<TokenStore.Sessao> sessao = tokenStore.validar(token);
        if (sessao.isEmpty()) {
            escreverErro(resp, HttpStatus.UNAUTHORIZED, "Nao autorizado",
                    "Token ausente ou invalido. Faca login em POST /login.", path);
            return false;
        }

        if (exigeAdmin(metodo, path)) {
            Perfil perfil = sessao.get().perfil();
            if (perfil != Perfil.ADMIN && perfil != Perfil.GERENTE) {
                escreverErro(resp, HttpStatus.FORBIDDEN, "Acesso negado",
                        "Seu perfil (" + perfil + ") nao tem permissao para esta operacao.", path);
                return false;
            }
        }

        req.setAttribute("usuarioId", sessao.get().usuarioId());
        return true;
    }

    private boolean isPublico(String metodo, String path) {
        if (path.equals("/login")) return true;
        if (metodo.equals("POST") && path.equals("/usuarios")) return true; // cadastro
        return false;
    }

    private boolean exigeAdmin(String metodo, String path) {
        if (path.equals("/usuarios") || path.startsWith("/usuarios/")) return true;
        boolean escrita = metodo.equals("POST") || metodo.equals("PUT") || metodo.equals("DELETE");
        if (!escrita) return false;
        return path.startsWith("/categorias") || path.startsWith("/produtos")
                || path.startsWith("/unidades") || path.startsWith("/estoque")
                || path.startsWith("/promocoes");
    }

    private String extrairToken(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private void escreverErro(HttpServletResponse resp, HttpStatus status, String erro,
                              String msg, String path) throws java.io.IOException {
        resp.setStatus(status.value());
        resp.setContentType("application/json;charset=UTF-8");
        ApiError body = new ApiError(status.value(), erro, msg, path);
        MAPPER.writeValue(resp.getWriter(), body);
    }
}