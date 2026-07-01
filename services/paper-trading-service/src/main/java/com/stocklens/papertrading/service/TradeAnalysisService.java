package com.stocklens.papertrading.service;

import com.stocklens.papertrading.client.ClaudeClient;
import com.stocklens.papertrading.client.CompanyServiceClient;
import com.stocklens.papertrading.dto.CompanyOverviewDto;
import com.stocklens.papertrading.dto.NewsItemDto;
import com.stocklens.papertrading.dto.TradeAnalysisDto;
import com.stocklens.papertrading.model.Trade;
import com.stocklens.papertrading.model.TradeAnalysisCache;
import com.stocklens.papertrading.repository.TradeAnalysisCacheRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TradeAnalysisService {

    private static final long CACHE_TTL_HOURS = 6;

    private static final String SYSTEM_PROMPT = """
            You are an investing coach reviewing a student's simulated trade. Given the trade \
            details, how the stock has actually performed since the trade, and recent news, \
            explain in plain language whether this was a good decision, why the price moved the \
            way it did, and what the student should learn from it. Be specific about causes \
            (earnings, sentiment, sector moves, valuation) rather than generic. Keep it under \
            250 words.""";

    private final PortfolioService portfolioService;
    private final CompanyServiceClient companyServiceClient;
    private final ClaudeClient claudeClient;
    private final TradeAnalysisCacheRepository cacheRepository;

    public TradeAnalysisService(PortfolioService portfolioService, CompanyServiceClient companyServiceClient,
                                 ClaudeClient claudeClient, TradeAnalysisCacheRepository cacheRepository) {
        this.portfolioService = portfolioService;
        this.companyServiceClient = companyServiceClient;
        this.claudeClient = claudeClient;
        this.cacheRepository = cacheRepository;
    }

    public TradeAnalysisDto analyze(String tradeId, boolean forceRefresh) {
        Trade trade = portfolioService.findTrade(tradeId)
                .orElseThrow(() -> new NoSuchElementException("No trade found with id " + tradeId));

        if (!forceRefresh) {
            Optional<TradeAnalysisCache> cached = cacheRepository.findById(tradeId);
            if (cached.isPresent() && isFresh(cached.get())) {
                TradeAnalysisCache c = cached.get();
                return new TradeAnalysisDto(tradeId, trade.getTicker(), c.getAnalysisText(), c.getGeneratedAt(), true);
            }
        }

        CompanyOverviewDto overview = companyServiceClient.overview(trade.getTicker());
        List<NewsItemDto> news = companyServiceClient.news(trade.getTicker());

        String prompt = buildPrompt(trade, overview, news);
        String analysisText = claudeClient.complete(SYSTEM_PROMPT, prompt, 600);

        Instant now = Instant.now();
        cacheRepository.save(new TradeAnalysisCache(tradeId, analysisText, now));
        return new TradeAnalysisDto(tradeId, trade.getTicker(), analysisText, now, false);
    }

    private boolean isFresh(TradeAnalysisCache cache) {
        return cache.getGeneratedAt().plus(CACHE_TTL_HOURS, ChronoUnit.HOURS).isAfter(Instant.now());
    }

    private String buildPrompt(Trade trade, CompanyOverviewDto overview, List<NewsItemDto> news) {
        double currentPrice = overview != null ? overview.price() : trade.getPrice();
        double changeSinceTrade = currentPrice - trade.getPrice();
        double changeSinceTradePct = trade.getPrice() == 0 ? 0 : (changeSinceTrade / trade.getPrice()) * 100;

        String newsSummary = news.stream()
                .limit(5)
                .map(n -> "- " + n.headline() + ": " + n.summary())
                .collect(Collectors.joining("\n"));

        return """
                Trade: %s %.2f shares of %s at $%.2f on %s
                Current price: $%.2f
                Change since trade: %+.2f (%+.2f%%)

                Recent news for %s:
                %s
                """.formatted(
                trade.getSide(), trade.getQuantity(), trade.getTicker(), trade.getPrice(), trade.getExecutedAt(),
                currentPrice, changeSinceTrade, changeSinceTradePct,
                trade.getTicker(),
                newsSummary.isBlank() ? "No recent news available." : newsSummary
        );
    }
}
