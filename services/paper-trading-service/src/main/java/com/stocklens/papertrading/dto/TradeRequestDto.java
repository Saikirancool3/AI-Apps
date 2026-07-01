package com.stocklens.papertrading.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TradeRequestDto(
        @NotBlank String ticker,
        @NotNull TradeSide side,
        @Positive double quantity
) {
}
