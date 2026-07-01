package com.stocklens.thesis.service;

import com.stocklens.thesis.client.ClaudeClient;
import com.stocklens.thesis.client.CompanyServiceClient;
import com.stocklens.thesis.config.ThesisProperties;
import com.stocklens.thesis.dto.CompanyFinancialsDto;
import com.stocklens.thesis.dto.CompanyOverviewDto;
import com.stocklens.thesis.dto.NewsItemDto;
import com.stocklens.thesis.dto.ThesisResponseDto;
import com.stocklens.thesis.model.ThesisCache;
import com.stocklens.thesis.repository.ThesisCacheRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ThesisService {

    private static final String SYSTEM_PROMPT = """
            You are an equity research assistant. Given a company's overview, financial \
            metrics, and recent news, write a concise investment thesis for a retail investor. \
            Cover: business quality, growth trajectory, valuation, key risks, and recent \
            sentiment from the news. Be balanced, not promotional. Keep it under 300 words \
            and use short paragraphs or bullet points.""";

    private final CompanyServiceClient companyServiceClient;
    private final ClaudeClient claudeClient;
    private final ThesisCacheRepository repository;
    private final ThesisProperties thesisProperties;

    public ThesisService(CompanyServiceClient companyServiceClient, ClaudeClient claudeClient,
                          ThesisCacheRepository repository, ThesisProperties thesisProperties) {
        this.companyServiceClient = companyServiceClient;
        this.claudeClient = claudeClient;
        this.repository = repository;
        this.thesisProperties = thesisProperties;
    }

    public ThesisResponseDto getThesis(String ticker, boolean forceRefresh) {
        String key = ticker.toUpperCase();
        if (!forceRefresh) {
            Optional<ThesisCache> cached = repository.findById(key);
            if (cached.isPresent() && isFresh(cached.get())) {
                ThesisCache c = cached.get();
                return new ThesisResponseDto(c.getTicker(), c.getThesisText(), c.getGeneratedAt(), true);
            }
        }

        CompanyOverviewDto overview = companyServiceClient.overview(key);
        CompanyFinancialsDto financials = companyServiceClient.financials(key);
        List<NewsItemDto> news = companyServiceClient.news(key);

        String userPrompt = buildUserPrompt(overview, financials, news);
        String thesisText = claudeClient.complete(SYSTEM_PROMPT, userPrompt, 800);

        Instant now = Instant.now();
        repository.save(new ThesisCache(key, thesisText, now));
        return new ThesisResponseDto(key, thesisText, now, false);
    }

    private boolean isFresh(ThesisCache cache) {
        return cache.getGeneratedAt()
                .plusSeconds(thesisProperties.getCacheTtlHours() * 3600)
                .isAfter(Instant.now());
    }

    private String buildUserPrompt(CompanyOverviewDto overview, CompanyFinancialsDto financials, List<NewsItemDto> news) {
        String newsSummary = news.stream()
                .limit(5)
                .map(n -> "- " + n.headline() + ": " + n.summary())
                .collect(Collectors.joining("\n"));

        return """
                Company: %s (%s)
                Exchange: %s | Sector: %s
                Price: %.2f (%.2f%%)
                Market Cap: %.0f
                P/E: %.2f | EPS (TTM): %.2f
                Revenue Growth YoY: %.2f%%

                Financials:
                Gross Margin: %.2f%%
                Net Margin: %.2f%%
                Return on Equity: %.2f%%
                Revenue per Share (TTM): %.2f

                Recent News:
                %s
                """.formatted(
                overview.name(), overview.ticker(),
                overview.exchange(), overview.sector(),
                overview.price(), overview.changePercent(),
                overview.marketCap(),
                overview.peRatio(), overview.eps(),
                overview.revenueGrowthYoy(),
                financials.grossMarginPct(),
                financials.netMarginPct(),
                financials.returnOnEquityPct(),
                financials.revenuePerShareTtm(),
                newsSummary.isBlank() ? "No recent news available." : newsSummary
        );
    }
}
