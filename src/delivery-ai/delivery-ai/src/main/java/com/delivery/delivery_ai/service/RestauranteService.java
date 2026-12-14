package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.repository.RestauranteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class RestauranteService {

    private final RestauranteRepository restauranteRepository;

    public RestauranteService(RestauranteRepository restauranteRepository) {
        this.restauranteRepository = restauranteRepository;
    }

    public Page<Restaurante> listarTodos(Pageable pageable) {
        return restauranteRepository.findAll(pageable);
    }

    public Restaurante buscarPorId(Long id) {
        return restauranteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Restaurante com ID " + id + " não encontrado."
                ));
    }

    public Restaurante salvar(Restaurante restaurante) {
        restaurante.setId(null);
        return restauranteRepository.save(restaurante);
    }

    public Restaurante atualizar(Long id, Restaurante dadosAtualizados) {
        Restaurante existente = buscarPorId(id);
        existente.setNome(dadosAtualizados.getNome());
        existente.setCategoria(dadosAtualizados.getCategoria());
        return restauranteRepository.save(existente);
    }

    public void deletar(Long id) {
        Restaurante existente = buscarPorId(id);
        restauranteRepository.delete(existente);
    }
}