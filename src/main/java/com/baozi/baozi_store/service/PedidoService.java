package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.*;
import com.baozi.baozi_store.exception.BusinessException;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.*;
import com.baozi.baozi_store.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioService usuarioService;
    private final UnidadeService unidadeService;
    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;
    private final PromocaoService promocaoService;

    public PedidoService(PedidoRepository pedidoRepository,
                         UsuarioService usuarioService,
                         UnidadeService unidadeService,
                         ProdutoService produtoService,
                         EstoqueService estoqueService,
                         PromocaoService promocaoService) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioService = usuarioService;
        this.unidadeService = unidadeService;
        this.produtoService = produtoService;
        this.estoqueService = estoqueService;
        this.promocaoService = promocaoService;
    }

    @Transactional
    public PedidoResponse criar(PedidoRequest req) {
        Usuario usuario = usuarioService.buscarEntidade(req.usuarioId());
        Unidade unidade = unidadeService.buscarEntidade(req.unidadeId());

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setUnidade(unidade);
        pedido.setCanal(req.canal());
        pedido.setStatus(StatusPedido.CRIADO);

        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedidoRequest itemReq : req.itens()) {
            Produto produto = produtoService.buscarEntidade(itemReq.produtoId());

            estoqueService.baixarEstoque(unidade.getId(), produto.getId(), itemReq.quantidade());

            // aplica a melhor promocao ativa sobre o preco 
            BigDecimal precoComPromocao = promocaoService.aplicarDesconto(produto, produto.getPreco());

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemReq.quantidade());
            item.setPrecoUnitario(precoComPromocao); // preco congelado (ja com desconto, se tiver)
            pedido.adicionarItem(item);

            total = total.add(item.getSubtotal());
        }
        pedido.setTotal(total);

        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(CanalPedido canal, StatusPedido status) {
        return pedidoRepository.buscarFiltrado(canal, status).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public PedidoResponse alterarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = buscarEntidade(id);
        StatusPedido atual = pedido.getStatus();

        if (atual == StatusPedido.ENTREGUE || atual == StatusPedido.CANCELADO) {
            throw new BusinessException("Pedido ja finalizado (" + atual + "), nao e possivel alterar o status.");
        }
        if (novoStatus == StatusPedido.CANCELADO) {
            for (ItemPedido item : pedido.getItens()) {
                estoqueService.reporEstoque(pedido.getUnidade().getId(),
                        item.getProduto().getId(), item.getQuantidade());
            }
        }
        pedido.setStatus(novoStatus);
        return toResponse(pedidoRepository.save(pedido));
    }

    Pedido buscarEntidade(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
    }

    private PedidoResponse toResponse(Pedido p) {
        List<ItemPedidoResponse> itens = p.getItens().stream()
                .map(i -> new ItemPedidoResponse(
                        i.getProduto().getId(),
                        i.getProduto().getNome(),
                        i.getQuantidade(),
                        i.getPrecoUnitario(),
                        i.getSubtotal()))
                .toList();
        return new PedidoResponse(
                p.getId(),
                p.getUsuario().getId(), p.getUsuario().getNome(),
                p.getUnidade().getId(), p.getUnidade().getNome(),
                p.getCanal(), p.getStatus(), p.getTotal(), p.getCriadoEm(),
                itens);
    }
}