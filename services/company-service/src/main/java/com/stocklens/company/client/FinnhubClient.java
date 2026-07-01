package com.stocklens.company.client;

import com.stocklens.company.dto.FinnhubMetrics;
import com.stocklens.company.dto.FinnhubNewsItem;
import com.stocklens.company.dto.FinnhubProfile;
import com.stocklens.company.dto.FinnhubQuote;
import com.stocklens.company.dto.FinnhubSearchResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

@Component
public class FinnhubClient {

    private final RestClient restClient;

    public FinnhubClient(RestClient finnhubRestClient) {
        this.restClient = finnhubRestClient;
    }

    public FinnhubSearchResponse search(String query) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/search").queryParam("q", query).build())
                .retrieve()
                .body(FinnhubSearchResponse.class);
    }

    public FinnhubQuote quote(String symbol) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/quote").queryParam("symbol", symbol).build())
                .retrieve()
                .body(FinnhubQuote.class);
    }

    public FinnhubProfile profile(String symbol) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/stock/profile2").queryParam("symbol", symbol).build())
                .retrieve()
                .body(FinnhubProfile.class);
    }

    public FinnhubMetrics metrics(String symbol) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/stock/metric")
                        .queryParam("symbol", symbol)
                        .queryParam("metric", "all")
                        .build())
                .retrieve()
                .body(FinnhubMetrics.class);
    }

    public List<FinnhubNewsItem> companyNews(String symbol, LocalDate from, LocalDate to) {
        FinnhubNewsItem[] items = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/company-news")
                        .queryParam("symbol", symbol)
                        .queryParam("from", from.toString())
                        .queryParam("to", to.toString())
                        .build())
                .retrieve()
                .body(FinnhubNewsItem[].class);
        return items == null ? List.of() : List.of(items);
    }
}
