package com.stocklens.company.controller;

import com.stocklens.company.dto.CompanyFinancialsDto;
import com.stocklens.company.dto.CompanyOverviewDto;
import com.stocklens.company.dto.NewsItemDto;
import com.stocklens.company.dto.SearchResultDto;
import com.stocklens.company.service.CompanyService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping("/api/companies/search")
    public List<SearchResultDto> search(@RequestParam String q) {
        return companyService.search(q);
    }

    @GetMapping("/api/companies/{ticker}/overview")
    public CompanyOverviewDto overview(@PathVariable String ticker) {
        return companyService.overview(ticker.toUpperCase());
    }

    @GetMapping("/api/companies/{ticker}/financials")
    public CompanyFinancialsDto financials(@PathVariable String ticker) {
        return companyService.financials(ticker.toUpperCase());
    }

    @GetMapping("/api/companies/{ticker}/news")
    public List<NewsItemDto> news(@PathVariable String ticker) {
        return companyService.news(ticker.toUpperCase());
    }
}
