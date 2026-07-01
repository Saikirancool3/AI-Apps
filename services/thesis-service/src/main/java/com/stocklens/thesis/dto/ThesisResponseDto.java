package com.stocklens.thesis.dto;

import java.time.Instant;

public record ThesisResponseDto(String ticker, String thesisText, Instant generatedAt, boolean cached) {
}
