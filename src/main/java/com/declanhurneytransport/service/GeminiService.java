package com.declanhurneytransport.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final ChatClient chatClient;

    public GeminiService(ChatClient.Builder builder) {

        this.chatClient = builder
                .defaultSystem("""
                    You are a helpful AI assistant.
                    You specialise in Java, Spring Boot,
                    software development and transport systems.

                    Provide clear and accurate answers.
                    Use examples where appropriate.
                    """)
                .build();
    }

    public String askGemini(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}