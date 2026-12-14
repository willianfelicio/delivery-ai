package com.delivery.delivery_ai.config;

import com.delivery.delivery_ai.model.Cliente;
import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.repository.ClienteRepository;
import com.delivery.delivery_ai.repository.PedidoRepository;
import com.delivery.delivery_ai.repository.RestauranteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final ClienteRepository clienteRepository;
    private final RestauranteRepository restauranteRepository;
    private final PedidoRepository pedidoRepository;

    public DataInitializer(ClienteRepository clienteRepository,
                           RestauranteRepository restauranteRepository,
                           PedidoRepository pedidoRepository) {
        this.clienteRepository = clienteRepository;
        this.restauranteRepository = restauranteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    public void run(String... args) {
        if (clienteRepository.count() == 0) {
            inicializarDados();
        }
    }

    private void inicializarDados() {
        // Clientes
        Cliente c1 = new Cliente();
        c1.setNome("João Silva");
        c1.setTelefone("(11) 99999-9999");
        c1.setEndereco("Rua das Flores, 123 - São Paulo/SP");

        Cliente c2 = new Cliente();
        c2.setNome("Maria Santos");
        c2.setTelefone("(11) 98888-8888");
        c2.setEndereco("Av. Paulista, 456 - São Paulo/SP");

        Cliente c3 = new Cliente();
        c3.setNome("Pedro Oliveira");
        c3.setTelefone("(21) 97777-7777");
        c3.setEndereco("Rua Copacabana, 789 - Rio de Janeiro/RJ");

        clienteRepository.saveAll(Arrays.asList(c1, c2, c3));

        // Restaurantes
        Restaurante r1 = new Restaurante();
        r1.setNome("Pizza Palace");
        r1.setCategoria("Pizzaria");

        Restaurante r2 = new Restaurante();
        r2.setNome("Burger House");
        r2.setCategoria("Hamburgueria");

        Restaurante r3 = new Restaurante();
        r3.setNome("Sushi Master");
        r3.setCategoria("Japonesa");

        Restaurante r4 = new Restaurante();
        r4.setNome("Cantina Italiana");
        r4.setCategoria("Italiana");

        restauranteRepository.saveAll(Arrays.asList(r1, r2, r3, r4));

        // Pedidos
        Pedido p1 = new Pedido();
        p1.setCliente(c1);
        p1.setRestaurante(r1);
        p1.setValorTotal(new BigDecimal("89.90"));
        p1.setStatus("ENTREGUE");

        Pedido p2 = new Pedido();
        p2.setCliente(c1);
        p2.setRestaurante(r2);
        p2.setValorTotal(new BigDecimal("45.50"));
        p2.setStatus("PREPARANDO");

        Pedido p3 = new Pedido();
        p3.setCliente(c2);
        p3.setRestaurante(r3);
        p3.setValorTotal(new BigDecimal("120.00"));
        p3.setStatus("CONFIRMADO");

        Pedido p4 = new Pedido();
        p4.setCliente(c3);
        p4.setRestaurante(r4);
        p4.setValorTotal(new BigDecimal("75.00"));
        p4.setStatus("CRIADO");

        pedidoRepository.saveAll(Arrays.asList(p1, p2, p3, p4));
    }
}