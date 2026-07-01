package com.stocklens.company.service;

import com.stocklens.company.client.FinnhubClient;
import com.stocklens.company.dto.CompanyFinancialsDto;
import com.stocklens.company.dto.CompanyOverviewDto;
import com.stocklens.company.dto.FinnhubMetrics;
import com.stocklens.company.dto.FinnhubProfile;
import com.stocklens.company.dto.FinnhubQuote;
import com.stocklens.company.dto.NewsItemDto;
import com.stocklens.company.dto.SearchResultDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class CompanyService {

    private final FinnhubClient finnhubClient;
    private final ResponseCacheService cache;

    public CompanyService(FinnhubClient finnhubClient, ResponseCacheService cache) {
        this.finnhubClient = finnhubClient;
        this.cache = cache;
    }

    public List<SearchResultDto> search(String query) {
        var response = finnhubClient.search(query);
        return response.result().stream()
                .filter(item -> "Common Stock".equalsIgnoreCase(item.type()))
                .map(item -> new SearchResultDto(item.symbol(), item.description()))
                .limit(10)
                .toList();
    }

    public CompanyOverviewDto overview(String ticker) {
        return cache.getOrFetch("overview:" + ticker, CompanyOverviewDto.class, () -> buildOverview(ticker));
    }

    public CompanyFinancialsDto financials(String ticker) {
        return cache.getOrFetch("financials:" + ticker, CompanyFinancialsDto.class, () -> buildFinancials(ticker));
    }

    public List<NewsItemDto> news(String ticker) {
        NewsItemDto[] cached = cache.getOrFetch("news:" + ticker, NewsItemDto[].class, () -> buildNews(ticker));
        return Arrays.asList(cached);
    }

    private CompanyOverviewDto buildOverview(String ticker) {
        FinnhubQuote quote = finnhubClient.quote(ticker);
        FinnhubProfile profile = finnhubClient.profile(ticker);
        FinnhubMetrics metrics = finnhubClient.metrics(ticker);

        double marketCap = profile.marketCapitalization() * 1_000_000;
        double revenueTtm = metrics.get("revenuePerShareTTM") * metrics.get("shareOutstandingTTM");

        return new CompanyOverviewDto(
                ticker,
                profile.name(),
                profile.exchange(),
                profile.finnhubIndustry(),
                quote.c(),
                quote.d(),
                quote.dp(),
                marketCap,
                metrics.get("peBasicExclExtraTTM"),
                metrics.get("epsInclExtraItemsTTM"),
                revenueTtm,
                metrics.get("revenueGrowthTTMYoy"),
                profile.logo()
        );
    }

    private CompanyFinancialsDto buildFinancials(String ticker) {
        FinnhubMetrics metrics = finnhubClient.metrics(ticker);
        return new CompanyFinancialsDto(
                ticker,
                metrics.get("grossMarginTTM"),
                metrics.get("netProfitMarginTTM"),
                metrics.get("roeTTM"),
                metrics.get("revenuePerShareTTM"),
                metrics.get("epsInclExtraItemsTTM"),
                metrics.get("peBasicExclExtraTTM"),
                metrics.get("revenueGrowthTTMYoy")
        );
    }

    private NewsItemDto[] buildNews(String ticker) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(14);
        return finnhubClient.companyNews(ticker, from, to).stream()
                .map(item -> new NewsItemDto(item.headline(), item.summary(), item.source(), item.url(), item.datetime()))
                .limit(20)
                .toArray(NewsItemDto[]::new);
    }
}
