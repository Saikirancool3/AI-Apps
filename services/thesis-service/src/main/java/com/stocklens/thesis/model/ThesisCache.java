package com.stocklens.thesis.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "thesis_cache")
public class ThesisCache {

    @Id
    private String ticker;
    private String thesisText;
    private Instant generatedAt;

    public ThesisCache() {
    }

    public ThesisCache(String ticker, String thesisText, Instant generatedAt) {
        this.ticker = ticker;
        this.thesisText = thesisText;
        this.generatedAt = generatedAt;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getThesisText() {
        return thesisText;
    }

    public void setThesisText(String thesisText) {
        this.thesisText = thesisText;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }
}
