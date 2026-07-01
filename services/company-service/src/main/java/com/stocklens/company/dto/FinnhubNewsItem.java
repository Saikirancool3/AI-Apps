package com.stocklens.company.dto;

public record FinnhubNewsItem(
        String category,
        long datetime,
        String headline,
        long id,
        String source,
        String summary,
        String url
) {
}
