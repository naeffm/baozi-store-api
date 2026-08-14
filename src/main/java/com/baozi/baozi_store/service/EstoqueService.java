package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.CardapioItemResponse;
import com.baozi.baozi_store.dto.EstoqueRequest;
import com.baozi.baozi_store.dto.EstoqueResponse;
import com.baozi.baozi_store.exception.BusinessException;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.Estoque;
import com.baozi.baozi_store.model.Produto;
import com.baozi.baozi_store.model.Unidade;
import com.baozi.baozi_store.repository.EstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final UnidadeService unidadeService;
    private final ProdutoService produtoService;

    public EstoqueService(EstoqueRepository estoqueRepository,
                          UnidadeService unidadeService,
                          ProdutoService produtoService) {
        this.estoqueRepository = estoqueRepository;
        this.unidadeService = unidadeService;
        this.produtoService = produtoService;
    }

    @Transactional(readOnly = true)
    public List<EstoqueResponse> listar(Long unidadeId) {
        List<Estoque> estoques = (unidadeId == null)
                ? estoqueRepository.findAll()
                : estoqueRepository.findByUnidadeId(unidadeId);
        return estoques.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EstoqueResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public EstoqueResponse criar(EstoqueRequest req) {
        if (estoqueRepository.existsByUnidadeIdAndProdutoId(req.unidadeId(), req.produtoId())) {
            throw new BusinessException(
                    "Ja existe estoque desse produto nessa unidade. Use PUT /estoque/{id} para ajustar a quantidade.");
        }
        Unidade unidade = unidadeService.buscarEntidade(req.unidadeId());
        Produto produto = produtoService.buscarEntidade(req.produtoId());
        Estoque e = new Estoque();
        e.setUnidade(unidade);
        e.setProduto(produto);
        e.setQuantidade(req.quantidade());
        return toResponse(estoqueRepository.save(e));
    }

    @Transactional
    public EstoqueResponse atualizarQuantidade(Long id, EstoqueRequest req) {
        Estoque e = buscarEntidade(id);
        e.setQuantidade(req.quantidade());
        return toResponse(estoqueRepository.save(e));
    }

    @Transactional
    public void deletar(Long id) {
        if (!estoqueRepository.existsById(id)) {
            throw new ResourceNotFoundException("Estoque", id);
        }
        estoqueRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<CardapioItemResponse> cardapioDaUnidade(Long unidadeId) {
        unidadeService.buscarEntidade(unidadeId);
        return estoqueRepository.findByUnidadeId(unidadeId).stream()
                .filter(e -> e.getProduto().isAtivo() && e.getQuantidade() > 0)
                .map(e -> {
                    Produto p = e.getProduto();
                    return new CardapioItemResponse(
                            p.getId(), p.getNome(), p.getDescricao(), p.getPreco(),
                            p.getCategoria().getNome(), e.getQuantidade());
                })
                .toList();
    }

    /** Baixa (subtrai) do estoque*/
    @Transactional
    public void baixarEstoque(Long unidadeId, Long produtoId, int quantidade) {
        Estoque e = estoqueRepository.findByUnidadeIdAndProdutoId(unidadeId, produtoId)
                .orElseThrow(() -> new BusinessException(
                        "Produto id " + produtoId + " nao possui estoque na unidade id " + unidadeId));
        if (e.getQuantidade() < quantidade) {
            throw new BusinessException("Estoque insuficiente para o produto id " + produtoId
                    + " (disponivel: " + e.getQuantidade() + ", pedido: " + quantidade + ")");
        }
        e.setQuantidade(e.getQuantidade() - quantidade);
        estoqueRepository.save(e);
    }

    /** repoe (soma de volta) ao estoque usado quando um pedido e cancelado. */
    @Transactional
    public void reporEstoque(Long unidadeId, Long produtoId, int quantidade) {
        estoqueRepository.findByUnidadeIdAndProdutoId(unidadeId, produtoId).ifPresent(e -> {
            e.setQuantidade(e.getQuantidade() + quantidade);
            estoqueRepository.save(e);
        });
    }

    Estoque buscarEntidade(Long id) {
        return estoqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estoque", id));
    }

    private EstoqueResponse toResponse(Estoque e) {
        return new EstoqueResponse(
                e.getId(),
                e.getUnidade().getId(), e.getUnidade().getNome(),
                e.getProduto().getId(), e.getProduto().getNome(),
                e.getQuantidade());
    }
}