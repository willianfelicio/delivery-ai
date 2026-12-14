package com.delivery.delivery_ai.controller;

import com.delivery.delivery_ai.model.Cliente;
import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Cliente cliente;
    private Restaurante restaurante;

    @BeforeEach
    void setUp() throws Exception {
        // Criar cliente
        Cliente c = new Cliente();
        c.setNome("Cliente Pedido");
        c.setTelefone("11999999999");
        c.setEndereco("Rua Pedido, 123");
        String clienteResponse = mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(c)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        cliente = objectMapper.readValue(clienteResponse, Cliente.class);

        // Criar restaurante
        Restaurante r = new Restaurante();
        r.setNome("Restaurante Pedido");
        r.setCategoria("Teste");
        String restauranteResponse = mockMvc.perform(post("/api/restaurantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(r)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        restaurante = objectMapper.readValue(restauranteResponse, Restaurante.class);
    }

    @Test
    void deveCriarPedidoViaPost() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("50.00"));
        pedido.setStatus("CRIADO");

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.cliente.id").value(cliente.getId()))
                .andExpect(jsonPath("$.restaurante.id").value(restaurante.getId()))
                .andExpect(jsonPath("$.valorTotal").value(50.00))
                .andExpect(jsonPath("$.status").value("CRIADO"));
    }

    @Test
    void deveRetornar400AoCriarPedidoSemCliente() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("30.00"));

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar400AoCriarPedidoSemRestaurante() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setValorTotal(new BigDecimal("30.00"));

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarTodosPedidos() throws Exception {
        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void deveBuscarPedidoPorId() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("40.00"));

        String response = mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Pedido criado = objectMapper.readValue(response, Pedido.class);

        mockMvc.perform(get("/api/pedidos/{id}", criado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorTotal").value(40.00));
    }

    @Test
    void deveRetornar404ParaPedidoInexistente() throws Exception {
        mockMvc.perform(get("/api/pedidos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveListarPedidosPorCliente() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("25.00"));
        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/pedidos/cliente/{clienteId}", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].cliente.id").value(cliente.getId()));
    }

    @Test
    void deveAtualizarStatusPedido() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("35.00"));

        String response = mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Pedido criado = objectMapper.readValue(response, Pedido.class);

        mockMvc.perform(patch("/api/pedidos/{id}/status", criado.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "ENTREGUE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"));
    }

    @Test
    void deveRetornar400AoAtualizarStatusSemCampoStatus() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("35.00"));

        String response = mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Pedido criado = objectMapper.readValue(response, Pedido.class);

        mockMvc.perform(patch("/api/pedidos/{id}/status", criado.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveDeletarPedido() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("45.00"));

        String response = mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Pedido criado = objectMapper.readValue(response, Pedido.class);

        mockMvc.perform(delete("/api/pedidos/{id}", criado.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/pedidos/{id}", criado.getId()))
                .andExpect(status().isNotFound());
    }
}