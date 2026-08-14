package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.EstoqueRequest;
import com.baozi.baozi_store.dto.EstoqueResponse;
import com.baozi.baozi_store.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping
    public List<EstoqueResponse> listar(@RequestParam(required = false) Long unidadeId) {
        return service.listar(unidadeId);
    }

    @GetMapping("/{id}")
    public EstoqueResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<EstoqueResponse> criar(@Valid @RequestBody EstoqueRequest req) {
        EstoqueResponse criado = service.criar(req);
        return ResponseEntity.created(URI.create("/estoque/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public EstoqueResponse atualizar(@PathVariable Long id, @Valid @RequestBody EstoqueRequest req) {
        return service.atualizarQuantidade(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
