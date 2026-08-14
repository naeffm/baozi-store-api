package com.baozi.baozi_store.repository;

import com.baozi.baozi_store.model.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstoqueRepository extends JpaRepository<Estoque, Long> {
    boolean existsByUnidadeIdAndProdutoId(Long unidadeId, Long produtoId);
    Optional<Estoque> findByUnidadeIdAndProdutoId(Long unidadeId, Long produtoId);
    List<Estoque> findByUnidadeId(Long unidadeId);
}
