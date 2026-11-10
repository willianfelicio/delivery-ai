package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    public List<Pedido> listarPedidosPorCliente(Long clienteId){
        return pedidoRepository.findByCliente_Id(clienteId);
    }

    public Optional<Pedido> buscarPorId(Long id){
        return pedidoRepository.findById(id);
    }
}