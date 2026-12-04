package com.example.ai_gateway.controller;

import com.example.ai_gateway.dto.ChatRequest;
import com.example.ai_gateway.dto.ChatResponse;
import com.example.ai_gateway.security.AppKeyRequired;
import com.example.ai_gateway.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai-gateway")
public class ChatController {

    private final ChatService service;

    ChatController (ChatService service) {
        this.service = service;
    }

    @PostMapping("/chat")
    @AppKeyRequired
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return new ResponseEntity<>(service.chat(request), HttpStatus.OK);
    }
}
