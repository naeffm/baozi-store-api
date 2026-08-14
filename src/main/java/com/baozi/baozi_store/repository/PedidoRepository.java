package com.baozi.baozi_store.repository;

import com.baozi.baozi_store.model.CanalPedido;
import com.baozi.baozi_store.model.Pedido;
import com.baozi.baozi_store.model.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("""
           SELECT p FROM Pedido p
           WHERE (:canal IS NULL OR p.canal = :canal)
             AND (:status IS NULL OR p.status = :status)
           ORDER BY p.criadoEm DESC
           """)
    List<Pedido> buscarFiltrado(@Param("canal") CanalPedido canal,
                                @Param("status") StatusPedido status);
}