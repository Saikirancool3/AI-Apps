package com.stocklens.papertrading.dto;

import java.time.Instant;

public record TradeDto(
        String id,
        String ticker,
        TradeSide side,
        double quantity,
        double price,
        double realizedPnl,
        Instant executedAt
) {
}
