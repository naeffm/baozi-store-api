package com.baozi.baozi_store.repository;

import com.baozi.baozi_store.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    boolean existsByPedidoId(Long pedidoId);
    Optional<Pagamento> findByPedidoId(Long pedidoId);
}