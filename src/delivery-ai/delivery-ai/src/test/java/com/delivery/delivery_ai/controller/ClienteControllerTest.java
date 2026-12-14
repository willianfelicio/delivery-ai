package com.delivery.delivery_ai.controller;

import com.delivery.delivery_ai.model.Cliente;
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
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCriarClienteViaPost() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setNome("João Teste");
        cliente.setTelefone("(11) 99999-9999");
        cliente.setEndereco("Rua Teste, 123");

        mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("João Teste"))
                .andExpect(jsonPath("$.telefone").value("(11) 99999-9999"))
                .andExpect(jsonPath("$.endereco").value("Rua Teste, 123"));
    }

    @Test
    void deveListarTodosClientes() throws Exception {
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void deveBuscarClientePorId() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setNome("Maria");
        cliente.setTelefone("(11) 98888-8888");
        cliente.setEndereco("Rua B");

        String response = mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Cliente criado = objectMapper.readValue(response, Cliente.class);

        mockMvc.perform(get("/api/clientes/{id}", criado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria"));
    }

    @Test
    void deveRetornar404ParaClienteInexistente() throws Exception {
        mockMvc.perform(get("/api/clientes/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarCliente() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setNome("Original");
        cliente.setTelefone("(11) 97777-7777");
        cliente.setEndereco("Rua C");

        String response = mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Cliente criado = objectMapper.readValue(response, Cliente.class);

        Cliente atualizado = new Cliente();
        atualizado.setNome("Atualizado");
        atualizado.setTelefone("(11) 96666-6666");
        atualizado.setEndereco("Rua D");

        mockMvc.perform(put("/api/clientes/{id}", criado.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Atualizado"))
                .andExpect(jsonPath("$.telefone").value("(11) 96666-6666"))
                .andExpect(jsonPath("$.endereco").value("Rua D"));
    }

    @Test
    void deveDeletarCliente() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setNome("Para Deletar");
        cliente.setTelefone("(11) 95555-5555");
        cliente.setEndereco("Rua E");

        String response = mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Cliente criado = objectMapper.readValue(response, Cliente.class);

        mockMvc.perform(delete("/api/clientes/{id}", criado.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clientes/{id}", criado.getId()))
                .andExpect(status().isNotFound());
    }
}