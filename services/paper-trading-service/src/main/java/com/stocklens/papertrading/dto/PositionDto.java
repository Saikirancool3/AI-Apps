package com.stocklens.papertrading.dto;

public record PositionDto(
        String ticker,
        String companyName,
        double quantity,
        double avgCost,
        double currentPrice,
        double marketValue,
        double unrealizedPnl,
        double unrealizedPnlPct
) {
}
