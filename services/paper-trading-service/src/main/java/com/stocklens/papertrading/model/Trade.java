package com.stocklens.papertrading.model;

import com.stocklens.papertrading.dto.TradeSide;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "trades")
public class Trade {

    @Id
    private String id;
    private String ticker;
    private TradeSide side;
    private double quantity;
    private double price;
    private double realizedPnl;
    private Instant executedAt;

    public Trade() {
    }

    public Trade(String ticker, TradeSide side, double quantity, double price, double realizedPnl, Instant executedAt) {
        this.ticker = ticker;
        this.side = side;
        this.quantity = quantity;
        this.price = price;
        this.realizedPnl = realizedPnl;
        this.executedAt = executedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public TradeSide getSide() {
        return side;
    }

    public void setSide(TradeSide side) {
        this.side = side;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getRealizedPnl() {
        return realizedPnl;
    }

    public void setRealizedPnl(double realizedPnl) {
        this.realizedPnl = realizedPnl;
    }

    public Instant getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(Instant executedAt) {
        this.executedAt = executedAt;
    }
}
