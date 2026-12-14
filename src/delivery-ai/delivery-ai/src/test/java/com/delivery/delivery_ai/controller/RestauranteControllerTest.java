package com.delivery.delivery_ai.controller;

import com.delivery.delivery_ai.model.Restaurante;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RestauranteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCriarRestauranteViaPost() throws Exception {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Pizza Palace");
        restaurante.setCategoria("Pizzaria");

        mockMvc.perform(post("/api/restaurantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(restaurante)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Pizza Palace"))
                .andExpect(jsonPath("$.categoria").value("Pizzaria"));
    }

    @Test
    void deveListarTodosRestaurantes() throws Exception {
        mockMvc.perform(get("/api/restaurantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void deveBuscarRestaurantePorId() throws Exception {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Burger House");
        restaurante.setCategoria("Hamburgueria");

        String response = mockMvc.perform(post("/api/restaurantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(restaurante)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Restaurante criado = objectMapper.readValue(response, Restaurante.class);

        mockMvc.perform(get("/api/restaurantes/{id}", criado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Burger House"));
    }

    @Test
    void deveRetornar404ParaRestauranteInexistente() throws Exception {
        mockMvc.perform(get("/api/restaurantes/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarRestaurante() throws Exception {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Original");
        restaurante.setCategoria("Categoria Original");

        String response = mockMvc.perform(post("/api/restaurantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(restaurante)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Restaurante criado = objectMapper.readValue(response, Restaurante.class);

        Restaurante atualizado = new Restaurante();
        atualizado.setNome("Atualizado");
        atualizado.setCategoria("Categoria Atualizada");

        mockMvc.perform(put("/api/restaurantes/{id}", criado.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Atualizado"))
                .andExpect(jsonPath("$.categoria").value("Categoria Atualizada"));
    }

    @Test
    void deveDeletarRestaurante() throws Exception {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Para Deletar");
        restaurante.setCategoria("Teste");

        String response = mockMvc.perform(post("/api/restaurantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(restaurante)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Restaurante criado = objectMapper.readValue(response, Restaurante.class);

        mockMvc.perform(delete("/api/restaurantes/{id}", criado.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/restaurantes/{id}", criado.getId()))
                .andExpect(status().isNotFound());
    }
}