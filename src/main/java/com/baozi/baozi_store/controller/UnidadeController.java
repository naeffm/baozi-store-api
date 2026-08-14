package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.CardapioItemResponse;
import com.baozi.baozi_store.dto.UnidadeRequest;
import com.baozi.baozi_store.dto.UnidadeResponse;
import com.baozi.baozi_store.service.EstoqueService;
import com.baozi.baozi_store.service.UnidadeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/unidades")
public class UnidadeController {

    private final UnidadeService service;
    private final EstoqueService estoqueService;

    public UnidadeController(UnidadeService service, EstoqueService estoqueService) {
        this.service = service;
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public List<UnidadeResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public UnidadeResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<UnidadeResponse> criar(@Valid @RequestBody UnidadeRequest req) {
        UnidadeResponse criada = service.criar(req);
        return ResponseEntity.created(URI.create("/unidades/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public UnidadeResponse atualizar(@PathVariable Long id, @Valid @RequestBody UnidadeRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}/cardapio")
    public List<CardapioItemResponse> cardapio(@PathVariable Long id) {
        return estoqueService.cardapioDaUnidade(id);
    }
}
