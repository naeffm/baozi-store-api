package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.PromocaoRequest;
import com.baozi.baozi_store.dto.PromocaoResponse;
import com.baozi.baozi_store.service.PromocaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/promocoes")
public class PromocaoController {

    private final PromocaoService service;

    public PromocaoController(PromocaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PromocaoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PromocaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<PromocaoResponse> criar(@Valid @RequestBody PromocaoRequest req) {
        PromocaoResponse criada = service.criar(req);
        return ResponseEntity.created(URI.create("/promocoes/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public PromocaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody PromocaoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}