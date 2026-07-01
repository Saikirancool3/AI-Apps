package com.stocklens.papertrading.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "trade_analysis_cache")
public class TradeAnalysisCache {

    @Id
    private String tradeId;
    private String analysisText;
    private Instant generatedAt;

    public TradeAnalysisCache() {
    }

    public TradeAnalysisCache(String tradeId, String analysisText, Instant generatedAt) {
        this.tradeId = tradeId;
        this.analysisText = analysisText;
        this.generatedAt = generatedAt;
    }

    public String getTradeId() {
        return tradeId;
    }

    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }

    public String getAnalysisText() {
        return analysisText;
    }

    public void setAnalysisText(String analysisText) {
        this.analysisText = analysisText;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }
}
