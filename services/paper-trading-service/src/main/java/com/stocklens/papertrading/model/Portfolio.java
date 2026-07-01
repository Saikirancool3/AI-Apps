package com.stocklens.papertrading.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "portfolio")
public class Portfolio {

    public static final String SINGLETON_ID = "default";

    @Id
    private String id = SINGLETON_ID;
    private double cash;
    private double startingCash;
    private List<Position> positions = new ArrayList<>();

    public Portfolio() {
    }

    public Portfolio(double cash, double startingCash) {
        this.cash = cash;
        this.startingCash = startingCash;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getCash() {
        return cash;
    }

    public void setCash(double cash) {
        this.cash = cash;
    }

    public double getStartingCash() {
        return startingCash;
    }

    public void setStartingCash(double startingCash) {
        this.startingCash = startingCash;
    }

    public List<Position> getPositions() {
        return positions;
    }

    public void setPositions(List<Position> positions) {
        this.positions = positions;
    }
}
