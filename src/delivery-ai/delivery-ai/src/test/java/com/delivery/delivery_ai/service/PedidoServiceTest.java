package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.model.Cliente;
import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.repository.ClienteRepository;
import com.delivery.delivery_ai.repository.PedidoRepository;
import com.delivery.delivery_ai.repository.RestauranteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PedidoServiceTest {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    private Cliente cliente;
    private Restaurante restaurante;

    @BeforeEach
    void setUp() {
        pedidoRepository.deleteAll();
        clienteRepository.deleteAll();
        restauranteRepository.deleteAll();

        cliente = new Cliente();
        cliente.setNome("Cliente Teste");
        cliente.setTelefone("11999999999");
        cliente.setEndereco("Rua Teste, 123");
        cliente = clienteRepository.save(cliente);

        restaurante = new Restaurante();
        restaurante.setNome("Restaurante Teste");
        restaurante.setCategoria("Teste");
        restaurante = restauranteRepository.save(restaurante);
    }

    @Test
    void deveCriarPedidoComSucesso() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("50.00"));
        pedido.setStatus("CRIADO");

        Pedido criado = pedidoService.criar(pedido);

        assertNotNull(criado.getId());
        assertEquals(cliente.getId(), criado.getCliente().getId());
        assertEquals(restaurante.getId(), criado.getRestaurante().getId());
        assertEquals(new BigDecimal("50.00"), criado.getValorTotal());
        assertEquals("CRIADO", criado.getStatus());
    }

    @Test
    void deveDefinirStatusPadraoComoCRIADOQuandoNaoInformado() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("30.00"));

        Pedido criado = pedidoService.criar(pedido);

        assertEquals("CRIADO", criado.getStatus());
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoSemCliente() {
        Pedido pedido = new Pedido();
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class, () -> {
            pedidoService.criar(pedido);
        });
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoSemRestaurante() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setValorTotal(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class, () -> {
            pedidoService.criar(pedido);
        });
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoComClienteInexistente() {
        Pedido pedido = new Pedido();
        Cliente clienteInexistente = new Cliente();
        clienteInexistente.setId(999L);
        pedido.setCliente(clienteInexistente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class, () -> {
            pedidoService.criar(pedido);
        });
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoComRestauranteInexistente() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        Restaurante restauranteInexistente = new Restaurante();
        restauranteInexistente.setId(999L);
        pedido.setRestaurante(restauranteInexistente);
        pedido.setValorTotal(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class, () -> {
            pedidoService.criar(pedido);
        });
    }

    @Test
    void deveListarTodosPedidos() {
        Pedido p1 = new Pedido();
        p1.setCliente(cliente);
        p1.setRestaurante(restaurante);
        p1.setValorTotal(new BigDecimal("10.00"));
        pedidoService.criar(p1);

        Pedido p2 = new Pedido();
        p2.setCliente(cliente);
        p2.setRestaurante(restaurante);
        p2.setValorTotal(new BigDecimal("20.00"));
        pedidoService.criar(p2);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Pedido> page = pedidoService.listarTodos(pageable);
        List<Pedido> pedidos = page.getContent();

        assertEquals(2, pedidos.size());
    }

    @Test
    void deveBuscarPedidoPorId() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("40.00"));
        Pedido salvo = pedidoService.criar(pedido);

        Pedido encontrado = pedidoService.buscarPorId(salvo.getId());

        assertEquals(new BigDecimal("40.00"), encontrado.getValorTotal());
    }

    @Test
    void deveListarPedidosPorCliente() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("15.00"));
        pedidoService.criar(pedido);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Pedido> page = pedidoService.listarPorCliente(cliente.getId(), pageable);
        List<Pedido> pedidos = page.getContent();

        assertEquals(1, pedidos.size());
        assertEquals(cliente.getId(), pedidos.get(0).getCliente().getId());
    }

    @Test
    void deveAtualizarStatusPedido() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("25.00"));
        Pedido salvo = pedidoService.criar(pedido);

        Pedido atualizado = pedidoService.atualizarStatus(salvo.getId(), "ENTREGUE");

        assertEquals("ENTREGUE", atualizado.getStatus());
    }

    @Test
    void deveDeletarPedido() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(new BigDecimal("35.00"));
        Pedido salvo = pedidoService.criar(pedido);

        pedidoService.deletar(salvo.getId());

        assertThrows(IllegalArgumentException.class, () -> {
            pedidoService.buscarPorId(salvo.getId());
        });
    }
}