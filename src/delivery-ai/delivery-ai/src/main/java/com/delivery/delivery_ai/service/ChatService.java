package com.delivery.delivery_ai.service;

import com.delivery.delivery_ai.config.GeminiConfig;
import com.delivery.delivery_ai.tool.DeliveryTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    @Autowired
    private GeminiConfig geminiConfig;

    @Autowired
    private DeliveryTools deliveryTools;

    public String processarMensagem(String mensagemUsusario){
        if (geminiConfig.getApiKey() == null || geminiConfig.getApiKey().isEmpty()){
            return "Erro: A chave GEMINI_API_KEY não foi configurada nas variáveis de ambiente.";
        }

        if (mensagemUsusario.toLowerCase().contains("restaurante")){
            var restaurantes = deliveryTools.listarRestaurante();
            return "Encontrei " + restaurantes.size() + " restaurantes cadastrados no sistema.";
        } else if (mensagemUsusario.toLowerCase().contains("pedido")) {
            return "Para consultar um pedido, por favor informe o ID numérico.";
        }

        return "Recebi seua mensagem: " + mensagemUsusario + ". Em breve processado via Gemini IA com Function Calling!";

    }
}
