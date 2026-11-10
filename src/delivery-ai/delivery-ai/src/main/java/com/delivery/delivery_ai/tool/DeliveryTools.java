package com.delivery.delivery_ai.tool;

import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.service.PedidoService;
import com.delivery.delivery_ai.service.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DeliveryTools {

    @Autowired
    private RestauranteService restauranteService;

    @Autowired
    private PedidoService pedidoService;

    public List<Restaurante> listarRestaurante(){
        return restauranteService.listarTodos();
    }

    public Optional<Pedido> consultarPedido(Long pedidoId){
        return pedidoService.buscarPorId(pedidoId);
    }
}
