package com.stocklens.papertrading.controller;

import com.stocklens.papertrading.dto.TradeAnalysisDto;
import com.stocklens.papertrading.dto.TradeDto;
import com.stocklens.papertrading.dto.TradeRequestDto;
import com.stocklens.papertrading.service.PortfolioService;
import com.stocklens.papertrading.service.TradeAnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TradeController {

    private final PortfolioService portfolioService;
    private final TradeAnalysisService tradeAnalysisService;

    public TradeController(PortfolioService portfolioService, TradeAnalysisService tradeAnalysisService) {
        this.portfolioService = portfolioService;
        this.tradeAnalysisService = tradeAnalysisService;
    }

    @PostMapping("/api/paper/trades")
    public TradeDto executeTrade(@Valid @RequestBody TradeRequestDto request) {
        return portfolioService.executeTrade(request);
    }

    @GetMapping("/api/paper/trades")
    public List<TradeDto> getTrades() {
        return portfolioService.getTradeHistory();
    }

    @GetMapping("/api/paper/trades/{tradeId}/analysis")
    public TradeAnalysisDto analyzeTrade(@PathVariable String tradeId,
                                          @RequestParam(defaultValue = "false") boolean refresh) {
        return tradeAnalysisService.analyze(tradeId, refresh);
    }
}
