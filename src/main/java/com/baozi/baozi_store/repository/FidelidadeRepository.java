package com.baozi.baozi_store.repository;

import com.baozi.baozi_store.model.Fidelidade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FidelidadeRepository extends JpaRepository<Fidelidade, Long> {
    Optional<Fidelidade> findByUsuarioId(Long usuarioId);
    boolean existsByUsuarioId(Long usuarioId);
}