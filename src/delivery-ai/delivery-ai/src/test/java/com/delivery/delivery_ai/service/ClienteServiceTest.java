package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.model.Cliente;
import com.delivery.delivery_ai.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ClienteServiceTest {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ClienteRepository clienteRepository;

    @BeforeEach
    void setUp() {
        clienteRepository.deleteAll();
    }

    @Test
    void deveCriarClienteComSucesso() {
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setTelefone("(11) 99999-9999");
        cliente.setEndereco("Rua A, 123");

        Cliente criado = clienteService.criar(cliente);

        assertNotNull(criado.getId());
        assertEquals("João Silva", criado.getNome());
        assertEquals("(11) 99999-9999", criado.getTelefone());
        assertEquals("Rua A, 123", criado.getEndereco());
    }

    @Test
    void deveListarTodosClientes() {
        Cliente c1 = new Cliente();
        c1.setNome("Cliente 1");
        c1.setTelefone("(11) 91111-1111");
        c1.setEndereco("Endereço 1");
        clienteService.criar(c1);

        Cliente c2 = new Cliente();
        c2.setNome("Cliente 2");
        c2.setTelefone("(11) 92222-2222");
        c2.setEndereco("Endereço 2");
        clienteService.criar(c2);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Cliente> page = clienteService.listarTodos(pageable);
        List<Cliente> clientes = page.getContent();

        assertEquals(2, clientes.size());
    }

    @Test
    void deveBuscarClientePorId() {
        Cliente cliente = new Cliente();
        cliente.setNome("Maria");
        cliente.setTelefone("(11) 93333-3333");
        cliente.setEndereco("Rua B, 456");
        Cliente salvo = clienteService.criar(cliente);

        Cliente encontrado = clienteService.buscarPorId(salvo.getId());

        assertEquals("Maria", encontrado.getNome());
    }

    @Test
    void deveLancarExcecaoAoBuscarClienteInexistente() {
        assertThrows(IllegalArgumentException.class, () -> {
            clienteService.buscarPorId(999L);
        });
    }

    @Test
    void deveAtualizarCliente() {
        Cliente cliente = new Cliente();
        cliente.setNome("Original");
        cliente.setTelefone("(11) 94444-4444");
        cliente.setEndereco("Rua C");
        Cliente salvo = clienteService.criar(cliente);

        Cliente dadosAtualizados = new Cliente();
        dadosAtualizados.setNome("Atualizado");
        dadosAtualizados.setTelefone("(11) 95555-5555");
        dadosAtualizados.setEndereco("Rua D");

        Cliente atualizado = clienteService.atualizar(salvo.getId(), dadosAtualizados);

        assertEquals("Atualizado", atualizado.getNome());
        assertEquals("(11) 95555-5555", atualizado.getTelefone());
        assertEquals("Rua D", atualizado.getEndereco());
    }

    @Test
    void deveDeletarCliente() {
        Cliente cliente = new Cliente();
        cliente.setNome("Para Deletar");
        cliente.setTelefone("(11) 96666-6666");
        cliente.setEndereco("Rua E");
        Cliente salvo = clienteService.criar(cliente);

        clienteService.deletar(salvo.getId());

        assertThrows(IllegalArgumentException.class, () -> {
            clienteService.buscarPorId(salvo.getId());
        });
    }
}