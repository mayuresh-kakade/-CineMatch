
package com.cinematch.controller;

import com.cinematch.dto.ChatRequest;
import com.cinematch.dto.ChatResponse;
import com.cinematch.service.GeminiChatService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class GeminiChatController {

    private final GeminiChatService geminiChatService;

    public GeminiChatController(GeminiChatService geminiChatService) {
        this.geminiChatService = geminiChatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request) {

        String reply = geminiChatService.generateResponse(
                request.getMessage()
        );

        return ResponseEntity.ok(new ChatResponse(reply));
    }
}
