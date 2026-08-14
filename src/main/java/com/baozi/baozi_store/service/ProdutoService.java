package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.ProdutoRequest;
import com.baozi.baozi_store.dto.ProdutoResponse;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.Categoria;
import com.baozi.baozi_store.model.Produto;
import com.baozi.baozi_store.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaService categoriaService;

    public ProdutoService(ProdutoRepository produtoRepository, CategoriaService categoriaService) {
        this.produtoRepository = produtoRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(Long categoriaId) {
        List<Produto> produtos = (categoriaId == null)
                ? produtoRepository.findAll()
                : produtoRepository.findByCategoriaId(categoriaId);
        return produtos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest req) {
        Categoria categoria = categoriaService.buscarEntidade(req.categoriaId());
        Produto p = new Produto();
        p.setNome(req.nome());
        p.setDescricao(req.descricao());
        p.setPreco(req.preco());
        p.setCategoria(categoria);
        p.setAtivo(req.ativo() == null || req.ativo());
        return toResponse(produtoRepository.save(p));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest req) {
        Produto p = buscarEntidade(id);
        Categoria categoria = categoriaService.buscarEntidade(req.categoriaId());
        p.setNome(req.nome());
        p.setDescricao(req.descricao());
        p.setPreco(req.preco());
        p.setCategoria(categoria);
        if (req.ativo() != null) {
            p.setAtivo(req.ativo());
        }
        return toResponse(produtoRepository.save(p));
    }

    @Transactional
    public void deletar(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produto", id);
        }
        produtoRepository.deleteById(id);
    }

    Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }

    private ProdutoResponse toResponse(Produto p) {
        return new ProdutoResponse(
                p.getId(),
                p.getNome(),
                p.getDescricao(),
                p.getPreco(),
                p.getCategoria().getId(),
                p.getCategoria().getNome(),
                p.isAtivo());
    }
}
