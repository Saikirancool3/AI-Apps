package com.stocklens.papertrading.dto;

import java.util.List;

public record PortfolioDto(
        double cash,
        double startingCash,
        List<PositionDto> positions,
        double positionsValue,
        double totalValue,
        double totalPnl,
        double totalPnlPct
) {
}
