package com.baozi.baozi_store.repository;

import com.baozi.baozi_store.model.Promocao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PromocaoRepository extends JpaRepository<Promocao, Long> {
    List<Promocao> findByAtivoTrue();
}