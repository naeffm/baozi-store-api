package com.baozi.baozi_store.controller;

import com.baozi.baozi_store.dto.PedidoRequest;
import com.baozi.baozi_store.dto.PedidoResponse;
import com.baozi.baozi_store.dto.StatusUpdateRequest;
import com.baozi.baozi_store.model.CanalPedido;
import com.baozi.baozi_store.model.StatusPedido;
import com.baozi.baozi_store.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest req) {
        PedidoResponse criado = service.criar(req);
        return ResponseEntity.created(URI.create("/pedidos/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<PedidoResponse> listar(
            @RequestParam(name = "canalPedido", required = false) CanalPedido canal,
            @RequestParam(required = false) StatusPedido status) {
        return service.listar(canal, status);
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}/status")
    public PedidoResponse alterarStatus(@PathVariable Long id,
                                        @Valid @RequestBody StatusUpdateRequest req) {
        return service.alterarStatus(id, req.status());
    }
}