package com.stocklens.watchlist.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "watchlist_items")
public class WatchlistItem {

    @Id
    private String ticker;
    private String companyName;
    private Instant addedAt;

    public WatchlistItem() {
    }

    public WatchlistItem(String ticker, String companyName, Instant addedAt) {
        this.ticker = ticker;
        this.companyName = companyName;
        this.addedAt = addedAt;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Instant getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(Instant addedAt) {
        this.addedAt = addedAt;
    }
}
