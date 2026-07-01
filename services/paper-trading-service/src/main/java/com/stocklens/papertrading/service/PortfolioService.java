package com.stocklens.papertrading.service;

import com.stocklens.papertrading.client.CompanyServiceClient;
import com.stocklens.papertrading.config.PortfolioProperties;
import com.stocklens.papertrading.dto.CompanyOverviewDto;
import com.stocklens.papertrading.dto.PortfolioDto;
import com.stocklens.papertrading.dto.PositionDto;
import com.stocklens.papertrading.dto.TradeDto;
import com.stocklens.papertrading.dto.TradeRequestDto;
import com.stocklens.papertrading.exception.TradeException;
import com.stocklens.papertrading.model.Portfolio;
import com.stocklens.papertrading.model.Position;
import com.stocklens.papertrading.model.Trade;
import com.stocklens.papertrading.repository.PortfolioRepository;
import com.stocklens.papertrading.repository.TradeRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final TradeRepository tradeRepository;
    private final CompanyServiceClient companyServiceClient;
    private final PortfolioProperties portfolioProperties;

    public PortfolioService(PortfolioRepository portfolioRepository, TradeRepository tradeRepository,
                             CompanyServiceClient companyServiceClient, PortfolioProperties portfolioProperties) {
        this.portfolioRepository = portfolioRepository;
        this.tradeRepository = tradeRepository;
        this.companyServiceClient = companyServiceClient;
        this.portfolioProperties = portfolioProperties;
    }

    public Portfolio loadOrCreatePortfolio() {
        return portfolioRepository.findById(Portfolio.SINGLETON_ID)
                .orElseGet(() -> portfolioRepository.save(
                        new Portfolio(portfolioProperties.getStartingCash(), portfolioProperties.getStartingCash())));
    }

    public PortfolioDto getPortfolio() {
        Portfolio portfolio = loadOrCreatePortfolio();

        List<PositionDto> positionDtos = portfolio.getPositions().stream()
                .filter(p -> p.getQuantity() > 0)
                .map(this::toPositionDto)
                .toList();

        double positionsValue = positionDtos.stream().mapToDouble(PositionDto::marketValue).sum();
        double totalValue = portfolio.getCash() + positionsValue;
        double totalPnl = totalValue - portfolio.getStartingCash();
        double totalPnlPct = portfolio.getStartingCash() == 0 ? 0 : (totalPnl / portfolio.getStartingCash()) * 100;

        return new PortfolioDto(
                portfolio.getCash(),
                portfolio.getStartingCash(),
                positionDtos,
                positionsValue,
                totalValue,
                totalPnl,
                totalPnlPct
        );
    }

    private PositionDto toPositionDto(Position position) {
        CompanyOverviewDto overview = companyServiceClient.overview(position.getTicker());
        double currentPrice = overview != null ? overview.price() : position.getAvgCost();
        String name = overview != null ? overview.name() : null;
        double marketValue = currentPrice * position.getQuantity();
        double costBasis = position.getAvgCost() * position.getQuantity();
        double unrealizedPnl = marketValue - costBasis;
        double unrealizedPnlPct = costBasis == 0 ? 0 : (unrealizedPnl / costBasis) * 100;

        return new PositionDto(
                position.getTicker(),
                name,
                position.getQuantity(),
                position.getAvgCost(),
                currentPrice,
                marketValue,
                unrealizedPnl,
                unrealizedPnlPct
        );
    }

    public TradeDto executeTrade(TradeRequestDto request) {
        String ticker = request.ticker().toUpperCase();
        CompanyOverviewDto overview = companyServiceClient.overview(ticker);
        if (overview == null) {
            throw new TradeException("Could not fetch a market price for " + ticker);
        }
        double price = overview.price();

        Portfolio portfolio = loadOrCreatePortfolio();
        double realizedPnl = switch (request.side()) {
            case BUY -> executeBuy(portfolio, ticker, request.quantity(), price);
            case SELL -> executeSell(portfolio, ticker, request.quantity(), price);
        };

        portfolioRepository.save(portfolio);

        Trade trade = new Trade(ticker, request.side(), request.quantity(), price, realizedPnl, Instant.now());
        trade = tradeRepository.save(trade);

        return new TradeDto(trade.getId(), trade.getTicker(), trade.getSide(), trade.getQuantity(),
                trade.getPrice(), trade.getRealizedPnl(), trade.getExecutedAt());
    }

    private double executeBuy(Portfolio portfolio, String ticker, double quantity, double price) {
        double cost = quantity * price;
        if (cost > portfolio.getCash()) {
            throw new TradeException("Insufficient cash: need " + cost + " but only have " + portfolio.getCash());
        }
        portfolio.setCash(portfolio.getCash() - cost);

        Position position = findPosition(portfolio, ticker);
        if (position == null) {
            portfolio.getPositions().add(new Position(ticker, quantity, price));
        } else {
            double totalCost = position.getAvgCost() * position.getQuantity() + cost;
            double totalQuantity = position.getQuantity() + quantity;
            position.setQuantity(totalQuantity);
            position.setAvgCost(totalCost / totalQuantity);
        }
        return 0;
    }

    private double executeSell(Portfolio portfolio, String ticker, double quantity, double price) {
        Position position = findPosition(portfolio, ticker);
        if (position == null || position.getQuantity() < quantity) {
            double owned = position == null ? 0 : position.getQuantity();
            throw new TradeException("Cannot sell " + quantity + " shares of " + ticker + ": only own " + owned);
        }

        double proceeds = quantity * price;
        double realizedPnl = (price - position.getAvgCost()) * quantity;

        portfolio.setCash(portfolio.getCash() + proceeds);
        position.setQuantity(position.getQuantity() - quantity);
        if (position.getQuantity() <= 0) {
            portfolio.getPositions().remove(position);
        }
        return realizedPnl;
    }

    private Position findPosition(Portfolio portfolio, String ticker) {
        return portfolio.getPositions().stream()
                .filter(p -> p.getTicker().equals(ticker))
                .findFirst()
                .orElse(null);
    }

    public List<TradeDto> getTradeHistory() {
        return tradeRepository.findAllByOrderByExecutedAtDesc().stream()
                .map(t -> new TradeDto(t.getId(), t.getTicker(), t.getSide(), t.getQuantity(),
                        t.getPrice(), t.getRealizedPnl(), t.getExecutedAt()))
                .toList();
    }

    public Optional<Trade> findTrade(String tradeId) {
        return tradeRepository.findById(tradeId);
    }

    public PortfolioDto reset() {
        portfolioRepository.deleteById(Portfolio.SINGLETON_ID);
        tradeRepository.deleteAll();
        return getPortfolio();
    }
}
