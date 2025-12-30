package com.fitness.aiservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
public class GeminiService
{
    private final WebClient webClient;
    private final String geminiApiUrl;
    private final String geminiApiKey;

    @Autowired
    public GeminiService(WebClient.Builder webClientBuilder,
                         @Value("${gemini.api.url}") String geminiApiUrl,
                         @Value("${gemini.api.key}") String geminiApiKey)
    {
        this.webClient = webClientBuilder.build();
        this.geminiApiUrl = geminiApiUrl;
        this.geminiApiKey = geminiApiKey;
    }

    public String getAnswers(String question){
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts" , new Object[]{
                                Map.of("text", question)
                        })
                }
        );

        String fullUri = String.format("%s/v1beta/models/gemini-2.5-flash-preview-09-2025:generateContent?key=%s",
                geminiApiUrl, geminiApiKey);

        return webClient.post()
                .uri(fullUri)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}