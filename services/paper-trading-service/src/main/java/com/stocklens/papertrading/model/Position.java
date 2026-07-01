package com.stocklens.papertrading.model;

public class Position {

    private String ticker;
    private double quantity;
    private double avgCost;

    public Position() {
    }

    public Position(String ticker, double quantity, double avgCost) {
        this.ticker = ticker;
        this.quantity = quantity;
        this.avgCost = avgCost;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getAvgCost() {
        return avgCost;
    }

    public void setAvgCost(double avgCost) {
        this.avgCost = avgCost;
    }
}
