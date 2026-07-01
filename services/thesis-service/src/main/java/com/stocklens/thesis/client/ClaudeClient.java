package com.stocklens.thesis.client;

import com.stocklens.thesis.config.AppProperties;
import com.stocklens.thesis.dto.ClaudeMessage;
import com.stocklens.thesis.dto.ClaudeRequest;
import com.stocklens.thesis.dto.ClaudeResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ClaudeClient {

    private final RestClient restClient;
    private final AppProperties properties;

    public ClaudeClient(RestClient anthropicRestClient, AppProperties properties) {
        this.restClient = anthropicRestClient;
        this.properties = properties;
    }

    public String complete(String systemPrompt, String userPrompt, int maxTokens) {
        ClaudeRequest request = new ClaudeRequest(
                properties.getModel(),
                maxTokens,
                systemPrompt,
                List.of(new ClaudeMessage("user", userPrompt))
        );
        ClaudeResponse response = restClient.post()
                .uri("/v1/messages")
                .body(request)
                .retrieve()
                .body(ClaudeResponse.class);
        return response == null ? "" : response.firstText();
    }
}
