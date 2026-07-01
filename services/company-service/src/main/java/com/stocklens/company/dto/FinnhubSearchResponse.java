package com.stocklens.company.dto;

import java.util.List;

public record FinnhubSearchResponse(int count, List<FinnhubSearchItem> result) {

    public record FinnhubSearchItem(String description, String displaySymbol, String symbol, String type) {
    }
}
