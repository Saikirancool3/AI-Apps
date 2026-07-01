package com.stocklens.papertrading.dto;

import java.util.List;

public record ClaudeResponse(String id, String role, List<ContentBlock> content) {

    public record ContentBlock(String type, String text) {
    }

    public String firstText() {
        if (content == null || content.isEmpty()) {
            return "";
        }
        return content.get(0).text();
    }
}
