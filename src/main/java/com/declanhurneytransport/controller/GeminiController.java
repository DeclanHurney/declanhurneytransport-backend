package com.declanhurneytransport.controller;

import com.declanhurneytransport.dto.GeminiRequest;
import com.declanhurneytransport.dto.GeminiResponse;
import com.declanhurneytransport.service.GeminiService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<GeminiResponse> askGemini(
            @RequestBody GeminiRequest request) {

        String answer = geminiService.askGemini(
                request.question());

        GeminiResponse response = new GeminiResponse(
                request.question(),
                answer
        );

        return ResponseEntity.ok(response);
    }
}