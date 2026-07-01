package com.stocklens.company.dto;

public record FinnhubProfile(
        String name,
        String ticker,
        String exchange,
        String finnhubIndustry,
        double marketCapitalization,
        String logo,
        String currency
) {
}
