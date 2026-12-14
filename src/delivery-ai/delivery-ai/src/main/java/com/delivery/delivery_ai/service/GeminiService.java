package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.config.GeminiConfig;
import com.delivery.delivery_ai.model.Cliente;
import com.delivery.delivery_ai.model.Pedido;
import com.delivery.delivery_ai.model.Restaurante;
import com.delivery.delivery_ai.repository.ClienteRepository;
import com.delivery.delivery_ai.repository.PedidoRepository;
import com.delivery.delivery_ai.repository.RestauranteRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GeminiService {

    private final GeminiConfig geminiConfig;
    private final ClienteRepository clienteRepository;
    private final RestauranteRepository restauranteRepository;
    private final PedidoRepository pedidoRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Autowired
    public GeminiService(GeminiConfig geminiConfig,
                         ClienteRepository clienteRepository,
                         RestauranteRepository restauranteRepository,
                         PedidoRepository pedidoRepository,
                         ObjectMapper objectMapper) {
        this.geminiConfig = geminiConfig;
        this.clienteRepository = clienteRepository;
        this.restauranteRepository = restauranteRepository;
        this.pedidoRepository = pedidoRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    public String processarMensagem(String mensagemUsuario, Long clienteId) {
        String apiKey = geminiConfig.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            return "Erro: A chave GEMINI_API_KEY não foi configurada nas variáveis de ambiente.";
        }

        try {
            // Buscar contexto do cliente se fornecido
            String contexto = "";
            if (clienteId != null) {
                Optional<Cliente> clienteOpt = clienteRepository.findById(clienteId);
                if (clienteOpt.isPresent()) {
                    Cliente cliente = clienteOpt.get();
                    List<Pedido> pedidos = pedidoRepository.findByCliente_Id(clienteId);
                    contexto = String.format("""
                            Contexto do cliente:
                            - Nome: %s
                            - Telefone: %s
                            - Endereço: %s
                            - Total de pedidos: %d
                            """, cliente.getNome(), cliente.getTelefone(), cliente.getEndereco(), pedidos.size());
                }
            }

            // Buscar restaurantes disponíveis
            List<Restaurante> restaurantes = restauranteRepository.findAll();
            String restaurantesInfo = restaurantes.stream()
                    .map(r -> String.format("- %s (%s)", r.getNome(), r.getCategoria()))
                    .reduce("", (a, b) -> a + "\n" + b);

            // Construir prompt com Function Calling
            String prompt = String.format("""
                    Você é um assistente de delivery de comida. Responda em português do Brasil.
                    
                    %s
                    
                    Restaurantes disponíveis:
                    %s
                    
                    Mensagem do usuário: %s
                    
                    Instruções:
                    1. Se o usuário pedir restaurantes, liste os disponíveis
                    2. Se o usuário quiser fazer um pedido, pergunte qual restaurante e itens
                    3. Se o usuário perguntar sobre pedidos anteriores, use o contexto
                    4. Seja amigável e útil
                    5. Para fazer pedidos reais, use as function calls disponíveis
                    """, contexto, restaurantesInfo, mensagemUsuario);

            return chamarGemini(prompt);
        } catch (Exception e) {
            return "Erro ao processar mensagem: " + e.getMessage();
        }
    }

    private String chamarGemini(String prompt) throws IOException, InterruptedException {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + geminiConfig.getApiKey();

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 1000,
                        "topP", 0.8,
                        "topK", 40
                )
        );

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode content = candidates.get(0).path("content");
                JsonNode parts = content.path("parts");
                if (parts.isArray() && parts.size() > 0) {
                    return parts.get(0).path("text").asText();
                }
            }
            return "Resposta vazia da IA.";
        } else {
            return "Erro na API Gemini: " + response.statusCode() + " - " + response.body();
        }
    }

    // Function Calling methods
    public List<Restaurante> listarRestaurantes() {
        return restauranteRepository.findAll();
    }

    public Optional<Pedido> consultarPedido(Long pedidoId) {
        return pedidoRepository.findById(pedidoId);
    }

    public List<Pedido> listarPedidosCliente(Long clienteId) {
        return pedidoRepository.findByCliente_Id(clienteId);
    }

    public Pedido criarPedido(Long clienteId, Long restauranteId, BigDecimal valorTotal) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurante não encontrado"));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setRestaurante(restaurante);
        pedido.setValorTotal(valorTotal);
        pedido.setStatus("CRIADO");

        return pedidoRepository.save(pedido);
    }
}