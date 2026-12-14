package com.delivery.delivery_ai.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    @Autowired
    private GeminiService geminiService;

    public String processarMensagem(String mensagemUsuario) {
        return processarMensagem(mensagemUsuario, null);
    }

    public String processarMensagem(String mensagemUsuario, Long clienteId) {
        return geminiService.processarMensagem(mensagemUsuario, clienteId);
    }
}