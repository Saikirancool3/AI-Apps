package com.stocklens.company.dto;

public record NewsItemDto(
        String headline,
        String summary,
        String source,
        String url,
        long datetime
) {
}
