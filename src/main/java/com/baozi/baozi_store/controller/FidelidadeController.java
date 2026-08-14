package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.ConsentimentoRequest;
import com.baozi.baozi_store.dto.FidelidadeRequest;
import com.baozi.baozi_store.dto.FidelidadeResponse;
import com.baozi.baozi_store.service.FidelidadeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/fidelidade")
public class FidelidadeController {

    private final FidelidadeService service;

    public FidelidadeController(FidelidadeService service) {
        this.service = service;
    }

    /** Adesao ao programa. */
    @PostMapping
    public ResponseEntity<FidelidadeResponse> aderir(@Valid @RequestBody FidelidadeRequest req) {
        FidelidadeResponse criada = service.aderir(req);
        return ResponseEntity.created(URI.create("/fidelidade/" + criada.id())).body(criada);
    }

    @GetMapping("/usuario/{usuarioId}")
    public FidelidadeResponse buscarPorUsuario(@PathVariable Long usuarioId) {
        return service.buscarPorUsuario(usuarioId);
    }

    /** Conceder/revogar consentimento */
    @PutMapping("/{id}/consentimento")
    public FidelidadeResponse atualizarConsentimento(@PathVariable Long id,
                                                     @Valid @RequestBody ConsentimentoRequest req) {
        return service.atualizarConsentimento(id, req.consentimento());
    }
}