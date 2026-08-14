package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.PagamentoRequest;
import com.baozi.baozi_store.dto.PagamentoResponse;
import com.baozi.baozi_store.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService service;

    public PagamentoController(PagamentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PagamentoResponse> pagar(@Valid @RequestBody PagamentoRequest req) {
        PagamentoResponse criado = service.pagar(req);
        return ResponseEntity.created(URI.create("/pagamentos/" + criado.id())).body(criado);
    }

    @GetMapping("/{id}")
    public PagamentoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping
    public PagamentoResponse buscarPorPedido(@RequestParam Long pedidoId) {
        return service.buscarPorPedido(pedidoId);
    }
}