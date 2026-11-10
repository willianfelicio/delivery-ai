package com.delivery.delivery_ai.repository;

import com.delivery.delivery_ai.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    // O Spring entende o underscore (_) para navegar dentro da entidade Cliente
    List<Pedido> findByCliente_Id(Long clienteId);
}