package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.repository.RestauranteRepository;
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
class RestauranteServiceTest {

    @Autowired
    private RestauranteService restauranteService;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @BeforeEach
    void setUp() {
        restauranteRepository.deleteAll();
    }

    @Test
    void deveSalvarRestauranteComSucesso() {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Pizza Hut");
        restaurante.setCategoria("Pizzaria");

        Restaurante salvo = restauranteService.salvar(restaurante);

        assertNotNull(salvo.getId());
        assertEquals("Pizza Hut", salvo.getNome());
        assertEquals("Pizzaria", salvo.getCategoria());
    }

    @Test
    void deveListarTodosRestaurantes() {
        Restaurante r1 = new Restaurante();
        r1.setNome("Restaurante 1");
        r1.setCategoria("Brasileira");
        restauranteService.salvar(r1);

        Restaurante r2 = new Restaurante();
        r2.setNome("Restaurante 2");
        r2.setCategoria("Japonesa");
        restauranteService.salvar(r2);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Restaurante> page = restauranteService.listarTodos(pageable);
        List<Restaurante> restaurantes = page.getContent();

        assertEquals(2, restaurantes.size());
    }

    @Test
    void deveBuscarRestaurantePorId() {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Burger King");
        restaurante.setCategoria("Hamburgueria");
        Restaurante salvo = restauranteService.salvar(restaurante);

        Restaurante encontrado = restauranteService.buscarPorId(salvo.getId());

        assertEquals("Burger King", encontrado.getNome());
    }

    @Test
    void deveLancarExcecaoAoBuscarRestauranteInexistente() {
        assertThrows(IllegalArgumentException.class, () -> {
            restauranteService.buscarPorId(999L);
        });
    }

    @Test
    void deveAtualizarRestaurante() {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Original");
        restaurante.setCategoria("Categoria Original");
        Restaurante salvo = restauranteService.salvar(restaurante);

        Restaurante dadosAtualizados = new Restaurante();
        dadosAtualizados.setNome("Atualizado");
        dadosAtualizados.setCategoria("Categoria Atualizada");

        Restaurante atualizado = restauranteService.atualizar(salvo.getId(), dadosAtualizados);

        assertEquals("Atualizado", atualizado.getNome());
        assertEquals("Categoria Atualizada", atualizado.getCategoria());
    }

    @Test
    void deveDeletarRestaurante() {
        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Para Deletar");
        restaurante.setCategoria("Teste");
        Restaurante salvo = restauranteService.salvar(restaurante);

        restauranteService.deletar(salvo.getId());

        assertThrows(IllegalArgumentException.class, () -> {
            restauranteService.buscarPorId(salvo.getId());
        });
    }
}