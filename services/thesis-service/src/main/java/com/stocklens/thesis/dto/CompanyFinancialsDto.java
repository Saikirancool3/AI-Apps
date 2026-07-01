package com.stocklens.thesis.dto;

public record CompanyFinancialsDto(
        String ticker,
        double grossMarginPct,
        double netMarginPct,
        double returnOnEquityPct,
        double revenuePerShareTtm,
        double epsTtm,
        double peRatio,
        double revenueGrowthYoy
) {
}
