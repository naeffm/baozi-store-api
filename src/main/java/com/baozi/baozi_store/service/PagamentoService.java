package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.PagamentoRequest;
import com.baozi.baozi_store.dto.PagamentoResponse;
import com.baozi.baozi_store.exception.BusinessException;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.*;
import com.baozi.baozi_store.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoService pedidoService;
    private final FidelidadeService fidelidadeService;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                            PedidoService pedidoService,
                            FidelidadeService fidelidadeService) {
        this.pagamentoRepository = pagamentoRepository;
        this.pedidoService = pedidoService;
        this.fidelidadeService = fidelidadeService;
    }

    /**
     * Processa o pagamento (MOCK): nao chama gateway externo, apenas simula
     * se aprovado, confirma o pedido e acumula pontos
     */
    @Transactional
    public PagamentoResponse pagar(PagamentoRequest req) {
        if (pagamentoRepository.existsByPedidoId(req.pedidoId())) {
            throw new BusinessException("O pedido id " + req.pedidoId() + " ja possui pagamento.");
        }
        Pedido pedido = pedidoService.buscarEntidade(req.pedidoId());

        boolean recusar = Boolean.TRUE.equals(req.simularRecusa());
        StatusPagamento status = recusar ? StatusPagamento.RECUSADO : StatusPagamento.APROVADO;

        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setMetodo(req.metodo());
        pagamento.setStatus(status);
        pagamento.setValor(pedido.getTotal());
        pagamento.setReferencia("MOCK-" + UUID.randomUUID());
        Pagamento salvo = pagamentoRepository.save(pagamento);

        if (status == StatusPagamento.APROVADO) {
            // confirma o pedido e credita pontos 
            pedidoService.alterarStatus(pedido.getId(), StatusPedido.CONFIRMADO);
            fidelidadeService.acumularPontos(pedido.getUsuario().getId(), pedido.getTotal());
        }
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscar(Long id) {
        Pagamento p = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento", id));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscarPorPedido(Long pedidoId) {
        Pagamento p = pagamentoRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pagamento do pedido id " + pedidoId + " nao encontrado"));
        return toResponse(p);
    }

    private PagamentoResponse toResponse(Pagamento p) {
        return new PagamentoResponse(p.getId(), p.getPedido().getId(), p.getMetodo(),
                p.getStatus(), p.getValor(), p.getReferencia(), p.getCriadoEm());
    }
}