package com.portfolio.service;

import com.portfolio.dto.*;
import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import com.portfolio.exception.ResourceNotFoundException;
import com.portfolio.repository.PortfolioHoldingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class PortfolioService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioService.class);

    private final PortfolioHoldingRepository holdingRepository;
    private final StockService stockService;
    private final MarketPriceService marketPriceService;

    public PortfolioService(PortfolioHoldingRepository holdingRepository,
                            StockService stockService,
                            MarketPriceService marketPriceService) {
        this.holdingRepository = holdingRepository;
        this.stockService = stockService;
        this.marketPriceService = marketPriceService;
    }

    public PortfolioSummaryResponse getUserPortfolio(String userId) {
        log.info("User '{}' requested portfolio view", userId);
        List<PortfolioHolding> entities = holdingRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<HoldingResponse> holdings = entities.stream()
                .map(this::toHoldingResponse)
                .toList();

        BigDecimal totalInvested = holdings.stream()
                .map(HoldingResponse::getInvestedValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalCurrent = holdings.stream()
                .map(HoldingResponse::getMarketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalGainLoss = totalCurrent.subtract(totalInvested).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalGainLossPct = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? totalGainLoss.multiply(BigDecimal.valueOf(100)).divide(totalInvested, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return PortfolioSummaryResponse.builder()
                .holdings(holdings)
                .totalInvestedValue(totalInvested)
                .totalCurrentValue(totalCurrent)
                .totalGainLoss(totalGainLoss)
                .totalGainLossPercent(totalGainLossPct)
                .build();
    }

    @Transactional
    public HoldingResponse addHolding(String userId, HoldingRequest request) {
        Stock stock = stockService.resolveValidStock(request.getTickerSymbol());
        Optional<PortfolioHolding> existing = holdingRepository.findByUserIdAndStockId(userId, stock.getId());

        PortfolioHolding holding;
        if (existing.isPresent()) {
            holding = existing.get();
            int totalQty = holding.getQuantity() + request.getQuantity();
            BigDecimal existingCost = holding.getBuyPrice().multiply(BigDecimal.valueOf(holding.getQuantity()));
            BigDecimal newCost = request.getBuyPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
            BigDecimal weightedAvg = existingCost.add(newCost)
                    .divide(BigDecimal.valueOf(totalQty), 2, RoundingMode.HALF_UP);
            holding.setQuantity(totalQty);
            holding.setBuyPrice(weightedAvg);
            log.info("User '{}' updated existing holding '{}' via add: qty={}, avgBuyPrice={}",
                    userId, stock.getTickerSymbol(), totalQty, weightedAvg);
        } else {
            holding = PortfolioHolding.builder()
                    .userId(userId)
                    .stock(stock)
                    .quantity(request.getQuantity())
                    .buyPrice(request.getBuyPrice().setScale(2, RoundingMode.HALF_UP))
                    .build();
            log.info("User '{}' added new holding '{}': qty={}, buyPrice={}",
                    userId, stock.getTickerSymbol(), request.getQuantity(), request.getBuyPrice());
        }

        PortfolioHolding saved = holdingRepository.save(holding);
        return toHoldingResponse(saved);
    }

    @Transactional
    public HoldingResponse updateHolding(String userId, Long holdingId, UpdateHoldingRequest request) {
        PortfolioHolding holding = holdingRepository.findByIdAndUserId(holdingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found with id: " + holdingId));

        holding.setQuantity(request.getQuantity());
        holding.setBuyPrice(request.getBuyPrice().setScale(2, RoundingMode.HALF_UP));

        PortfolioHolding updated = holdingRepository.save(holding);
        log.info("User '{}' updated holding id={} ({}): qty={}, buyPrice={}",
                userId, holdingId, holding.getStock().getTickerSymbol(), request.getQuantity(), request.getBuyPrice());
        return toHoldingResponse(updated);
    }

    @Transactional
    public void deleteHolding(String userId, Long holdingId) {
        PortfolioHolding holding = holdingRepository.findByIdAndUserId(holdingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found with id: " + holdingId));

        holdingRepository.delete(holding);
        log.info("User '{}' deleted holding id={} ({})", userId, holdingId, holding.getStock().getTickerSymbol());
    }

    @Transactional
    public void deleteAllHoldings(String userId) {
        holdingRepository.deleteByUserId(userId);
        log.info("User '{}' deleted all portfolio holdings", userId);
    }

    public HoldingResponse toHoldingResponse(PortfolioHolding holding) {
        Stock stock = holding.getStock();
        StockPriceDto priceDto = marketPriceService.getLivePrice(stock);
        BigDecimal currentPrice = priceDto.getCurrentPrice();

        BigDecimal qty = BigDecimal.valueOf(holding.getQuantity());
        BigDecimal investedValue = holding.getBuyPrice().multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal currentValue = currentPrice.multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gainLoss = currentPrice.subtract(holding.getBuyPrice()).multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gainLossPct = investedValue.compareTo(BigDecimal.ZERO) > 0
                ? gainLoss.multiply(BigDecimal.valueOf(100)).divide(investedValue, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return HoldingResponse.builder()
                .id(holding.getId())
                .ticker(stock.getTickerSymbol())
                .company(stock.getCompanyName())
                .quantity(holding.getQuantity())
                .buyPrice(holding.getBuyPrice())
                .livePrice(currentPrice)
                .investedValue(investedValue)
                .marketValue(currentValue)
                .gainLoss(gainLoss)
                .gainLossPercent(gainLossPct)
                .updatedAt(holding.getUpdatedAt())
                .build();
    }
}
