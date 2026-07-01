package com.stocklens.papertrading.client;

import com.stocklens.papertrading.config.AnthropicProperties;
import com.stocklens.papertrading.dto.ClaudeMessage;
import com.stocklens.papertrading.dto.ClaudeRequest;
import com.stocklens.papertrading.dto.ClaudeResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ClaudeClient {

    private final RestClient restClient;
    private final AnthropicProperties properties;

    public ClaudeClient(RestClient anthropicRestClient, AnthropicProperties properties) {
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
