package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.model.Cliente;
import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.repository.ClienteRepository;
import com.delivery.delivery_ai.repository.PedidoRepository;
import com.delivery.delivery_ai.repository.RestauranteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final RestauranteRepository restauranteRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteRepository clienteRepository,
                         RestauranteRepository restauranteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.restauranteRepository = restauranteRepository;
    }

    public Page<Pedido> listarTodos(Pageable pageable) {
        return pedidoRepository.findAll(pageable);
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido com ID " + id + " não encontrado."));
    }

    public Page<Pedido> listarPorCliente(Long clienteId, Pageable pageable) {
        return pedidoRepository.findByCliente_Id(clienteId, pageable);
    }

    public Pedido criar(Pedido pedido) {
        Long clienteId = pedido.getCliente() != null ? pedido.getCliente().getId() : null;
        Long restauranteId = pedido.getRestaurante() != null ? pedido.getRestaurante().getId() : null;

        if (clienteId == null) {
            throw new IllegalArgumentException("Informe o ID do cliente para criar o pedido.");
        }
        if (restauranteId == null) {
            throw new IllegalArgumentException("Informe o ID do restaurante para criar o pedido.");
        }

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente com ID " + clienteId + " não encontrado. Realize o cadastro do usuário antes de prosseguir."
                ));

        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Restaurante com ID " + restauranteId + " não encontrado."
                ));

        pedido.setId(null);
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);

        if (pedido.getStatus() == null || pedido.getStatus().isBlank()) {
            pedido.setStatus("CRIADO");
        }

        return pedidoRepository.save(pedido);
    }

    public Pedido atualizarStatus(Long id, String novoStatus) {
        Pedido pedido = buscarPorId(id);
        pedido.setStatus(novoStatus);
        return pedidoRepository.save(pedido);
    }

    public void deletar(Long id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.delete(pedido);
    }
}