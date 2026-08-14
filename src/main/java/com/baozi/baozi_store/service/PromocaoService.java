package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.PromocaoRequest;
import com.baozi.baozi_store.dto.PromocaoResponse;
import com.baozi.baozi_store.exception.BusinessException;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.Categoria;
import com.baozi.baozi_store.model.Produto;
import com.baozi.baozi_store.model.Promocao;
import com.baozi.baozi_store.model.TipoPromocao;
import com.baozi.baozi_store.repository.PromocaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class PromocaoService {

    private final PromocaoRepository repository;
    private final CategoriaService categoriaService;

    public PromocaoService(PromocaoRepository repository, CategoriaService categoriaService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<PromocaoResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PromocaoResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public PromocaoResponse criar(PromocaoRequest req) {
        validarPeriodo(req);
        Promocao p = new Promocao();
        aplicarDados(p, req);
        return toResponse(repository.save(p));
    }

    @Transactional
    public PromocaoResponse atualizar(Long id, PromocaoRequest req) {
        validarPeriodo(req);
        Promocao p = buscarEntidade(id);
        aplicarDados(p, req);
        return toResponse(repository.save(p));
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Promocao", id);
        }
        repository.deleteById(id);
    }

    /**
     * Aplica a melhor promocao ativa sobre o preco de um produto, se nao houver
     * promocao valida hoje para a categoria do produto, devolve o preco original.
     */
    @Transactional(readOnly = true)
    public BigDecimal aplicarDesconto(Produto produto, BigDecimal precoBase) {
        LocalDate hoje = LocalDate.now();
        BigDecimal melhor = precoBase;
        for (Promocao promo : repository.findByAtivoTrue()) {
            boolean noPeriodo = !hoje.isBefore(promo.getInicio()) && !hoje.isAfter(promo.getFim());
            boolean categoriaBate = promo.getCategoria() == null
                    || promo.getCategoria().getId().equals(produto.getCategoria().getId());
            if (noPeriodo && categoriaBate) {
                BigDecimal comDesconto = calcular(precoBase, promo);
                if (comDesconto.compareTo(melhor) < 0) {
                    melhor = comDesconto;
                }
            }
        }
        return melhor;
    }

    private BigDecimal calcular(BigDecimal precoBase, Promocao promo) {
        BigDecimal preco;
        if (promo.getTipo() == TipoPromocao.PERCENTUAL) {
            BigDecimal desconto = precoBase.multiply(promo.getValor())
                    .divide(BigDecimal.valueOf(100));
            preco = precoBase.subtract(desconto);
        } else {
            preco = precoBase.subtract(promo.getValor());
        }
        return preco.max(BigDecimal.ZERO); // nunca abaixo de zero
    }

    private void validarPeriodo(PromocaoRequest req) {
        if (req.fim().isBefore(req.inicio())) {
            throw new BusinessException("A data fim nao pode ser anterior a data inicio.");
        }
    }

    private void aplicarDados(Promocao p, PromocaoRequest req) {
        p.setDescricao(req.descricao());
        p.setTipo(req.tipo());
        p.setValor(req.valor());
        p.setInicio(req.inicio());
        p.setFim(req.fim());
        p.setAtivo(req.ativo() == null || req.ativo());
        if (req.categoriaId() == null) {
            p.setCategoria(null);
        } else {
            Categoria categoria = categoriaService.buscarEntidade(req.categoriaId());
            p.setCategoria(categoria);
        }
    }

    Promocao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promocao", id));
    }

    private PromocaoResponse toResponse(Promocao p) {
        Long catId = p.getCategoria() == null ? null : p.getCategoria().getId();
        String catNome = p.getCategoria() == null ? null : p.getCategoria().getNome();
        return new PromocaoResponse(p.getId(), p.getDescricao(), p.getTipo(), p.getValor(),
                catId, catNome, p.getInicio(), p.getFim(), p.isAtivo());
    }
}