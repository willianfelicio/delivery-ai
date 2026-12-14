package com.delivery.delivery_ai.repository;

import com.delivery.delivery_ai.model.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Page<Pedido> findByCliente_Id(Long clienteId, Pageable pageable);
    List<Pedido> findByCliente_Id(Long clienteId);
}