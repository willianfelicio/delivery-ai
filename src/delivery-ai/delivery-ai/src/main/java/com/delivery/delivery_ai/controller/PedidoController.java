package com.delivery.delivery_ai.controller;

import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id){
        Optional<Pedido> pedidoOpt = pedidoService.buscarPorId(id);

        if (pedidoOpt.isPresent()){
            return ResponseEntity.ok(pedidoOpt.get());
        }

        return ResponseEntity.notFound().build();
    }
}