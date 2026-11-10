package com.delivery.delivery_ai.controller;

import com.delivery.delivery_ai.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping
    public ResponseEntity<String> conversar(@RequestBody String mensagem){
        String resposta = chatService.processarMensagem(mensagem);
        return ResponseEntity.ok(resposta);
    }
}
