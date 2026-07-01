package com.stocklens.papertrading.controller;

import com.stocklens.papertrading.dto.PortfolioDto;
import com.stocklens.papertrading.service.PortfolioService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping("/api/paper/portfolio")
    public PortfolioDto getPortfolio() {
        return portfolioService.getPortfolio();
    }

    @PostMapping("/api/paper/reset")
    public PortfolioDto reset() {
        return portfolioService.reset();
    }
}
