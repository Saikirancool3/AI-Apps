package com.stocklens.thesis.dto;

import java.util.List;

public record ClaudeRequest(String model, int max_tokens, String system, List<ClaudeMessage> messages) {
}
