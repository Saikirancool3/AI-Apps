package com.stocklens.thesis.client;

import com.stocklens.thesis.dto.CompanyFinancialsDto;
import com.stocklens.thesis.dto.CompanyOverviewDto;
import com.stocklens.thesis.dto.NewsItemDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class CompanyServiceClient {

    private final RestClient restClient;

    public CompanyServiceClient(RestClient companyServiceRestClient) {
        this.restClient = companyServiceRestClient;
    }

    public CompanyOverviewDto overview(String ticker) {
        return restClient.get().uri("/api/companies/{ticker}/overview", ticker)
                .retrieve().body(CompanyOverviewDto.class);
    }

    public CompanyFinancialsDto financials(String ticker) {
        return restClient.get().uri("/api/companies/{ticker}/financials", ticker)
                .retrieve().body(CompanyFinancialsDto.class);
    }

    public List<NewsItemDto> news(String ticker) {
        NewsItemDto[] items = restClient.get().uri("/api/companies/{ticker}/news", ticker)
                .retrieve().body(NewsItemDto[].class);
        return items == null ? List.of() : List.of(items);
    }
}
