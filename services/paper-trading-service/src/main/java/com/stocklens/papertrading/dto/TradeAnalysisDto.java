package com.stocklens.papertrading.dto;

import java.time.Instant;

public record TradeAnalysisDto(
        String tradeId,
        String ticker,
        String analysisText,
        Instant generatedAt,
        boolean cached
) {
}
