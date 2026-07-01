package com.stocklens.papertrading.dto;

public record CompanyOverviewDto(
        String ticker,
        String name,
        String exchange,
        String sector,
        double price,
        double change,
        double changePercent,
        double marketCap,
        double peRatio,
        double eps,
        double revenueTtm,
        double revenueGrowthYoy,
        String logoUrl
) {
}
