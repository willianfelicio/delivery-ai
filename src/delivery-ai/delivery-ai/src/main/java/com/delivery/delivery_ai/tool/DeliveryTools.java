package com.delivery.delivery_ai.tool;

import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.service.PedidoService;
import com.delivery.delivery_ai.service.RestauranteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeliveryTools {

    private final RestauranteService restauranteService;
    private final PedidoService pedidoService;

    public DeliveryTools(RestauranteService restauranteService, PedidoService pedidoService) {
        this.restauranteService = restauranteService;
        this.pedidoService = pedidoService;
    }

    public List<Restaurante> listarRestaurante() {
        Pageable pageable = PageRequest.of(0, 100);
        Page<Restaurante> page = restauranteService.listarTodos(pageable);
        return page.getContent();
    }

    public Pedido consultarPedido(Long pedidoId) {
        return pedidoService.buscarPorId(pedidoId);
    }
}