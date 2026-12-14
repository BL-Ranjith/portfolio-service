package com.portfolio.service;

import com.portfolio.dto.*;
import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import com.portfolio.repository.PortfolioHoldingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class PortfolioHealthService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioHealthService.class);
    private static final String DISCLAIMER =
            "Informational analysis based on your current holdings. This is not investment advice or a prediction.";
    private static final String WHAT_IF_DISCLAIMER =
            "Hypothetical movement only; actual holdings will not change.";

    private final PortfolioHoldingRepository holdingRepository;
    private final MarketPriceService marketPriceService;

    public PortfolioHealthService(PortfolioHoldingRepository holdingRepository,
                                  MarketPriceService marketPriceService) {
        this.holdingRepository = holdingRepository;
        this.marketPriceService = marketPriceService;
    }

    public PortfolioHealthResponse analyzePortfolioHealth(String userId) {
        log.info("User '{}' accessed Portfolio Health Analyzer", userId);
        List<HoldingAllocationDto> baseHoldings = loadValidHoldings(userId);

        if (baseHoldings.isEmpty()) {
            return PortfolioHealthResponse.builder()
                    .healthScore(0)
                    .profileLabel("Empty portfolio")
                    .disclaimer(DISCLAIMER)
                    .holdingsCount(0)
                    .totalInvestedValue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .totalCurrentValue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .totalGainLoss(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .totalGainLossPercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .largestHoldingSymbol(null)
                    .largestHoldingWeightPercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .allocations(List.of())
                    .observations(List.of("No holdings found. Add stocks to your portfolio to view health analysis."))
                    .build();
        }

        BigDecimal totalInvested = baseHoldings.stream()
                .map(HoldingAllocationDto::getInvestedValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalCurrent = baseHoldings.stream()
                .map(HoldingAllocationDto::getMarketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalGainLoss = totalCurrent.subtract(totalInvested).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalReturnPct = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? totalGainLoss.multiply(BigDecimal.valueOf(100)).divide(totalInvested, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        List<HoldingAllocationDto> weightedHoldings = baseHoldings.stream()
                .map(h -> {
                    BigDecimal weight = totalCurrent.compareTo(BigDecimal.ZERO) > 0
                            ? h.getMarketValue().multiply(BigDecimal.valueOf(100))
                                    .divide(totalCurrent, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                    h.setWeightPercent(weight);
                    return h;
                })
                .sorted(Comparator.comparing(HoldingAllocationDto::getWeightPercent).reversed())
                .toList();

        HoldingAllocationDto largest = weightedHoldings.get(0);
        int count = weightedHoldings.size();
        int score = calculateHealthScore(count, largest.getWeightPercent(), totalReturnPct);
        String profileLabel = resolveProfileLabel(score);
        List<String> observations = buildObservations(weightedHoldings, largest, totalReturnPct);

        return PortfolioHealthResponse.builder()
                .healthScore(score)
                .profileLabel(profileLabel)
                .disclaimer(DISCLAIMER)
                .holdingsCount(count)
                .totalInvestedValue(totalInvested)
                .totalCurrentValue(totalCurrent)
                .totalGainLoss(totalGainLoss)
                .totalGainLossPercent(totalReturnPct)
                .largestHoldingSymbol(largest.getTickerSymbol())
                .largestHoldingWeightPercent(largest.getWeightPercent())
                .allocations(weightedHoldings)
                .observations(observations)
                .build();
    }

    public WhatIfScenarioResponse simulateWhatIf(String userId, WhatIfScenarioRequest request) {
        String scope = (request.getScope() == null || request.getScope().isBlank())
                ? "ALL"
                : request.getScope().trim().toUpperCase();
        BigDecimal pctChange = request.getPercentageChange();

        log.info("User '{}' ran what-if scenario: scope={}, percentageChange={}%", userId, scope, pctChange);

        List<HoldingAllocationDto> holdings = loadValidHoldings(userId);
        if (holdings.isEmpty()) {
            return WhatIfScenarioResponse.builder()
                    .scope(scope)
                    .percentageChange(pctChange)
                    .currentValue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .estimatedValue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .estimatedImpact(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .currentReturnPercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .estimatedReturnPercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .disclaimer(WHAT_IF_DISCLAIMER)
                    .build();
        }

        boolean applyToAll = "ALL".equals(scope) || "ENTIRE_PORTFOLIO".equals(scope);
        if (!applyToAll) {
            boolean exists = holdings.stream().anyMatch(h -> h.getTickerSymbol().equalsIgnoreCase(scope));
            if (!exists) {
                throw new IllegalArgumentException("Holding not found in portfolio for scope: " + scope);
            }
        }

        BigDecimal totalInvested = holdings.stream()
                .map(HoldingAllocationDto::getInvestedValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal currentValue = holdings.stream()
                .map(HoldingAllocationDto::getMarketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal multiplier = BigDecimal.ONE.add(
                pctChange.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));

        BigDecimal estimatedValue = holdings.stream()
                .map(h -> {
                    if (applyToAll || h.getTickerSymbol().equalsIgnoreCase(scope)) {
                        return h.getMarketValue().multiply(multiplier);
                    }
                    return h.getMarketValue();
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal estimatedImpact = estimatedValue.subtract(currentValue).setScale(2, RoundingMode.HALF_UP);

        BigDecimal currentReturnPct = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? currentValue.subtract(totalInvested).multiply(BigDecimal.valueOf(100))
                        .divide(totalInvested, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal estimatedReturnPct = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? estimatedValue.subtract(totalInvested).multiply(BigDecimal.valueOf(100))
                        .divide(totalInvested, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return WhatIfScenarioResponse.builder()
                .scope(scope)
                .percentageChange(pctChange.setScale(2, RoundingMode.HALF_UP))
                .currentValue(currentValue)
                .estimatedValue(estimatedValue)
                .estimatedImpact(estimatedImpact)
                .currentReturnPercent(currentReturnPct)
                .estimatedReturnPercent(estimatedReturnPct)
                .disclaimer(WHAT_IF_DISCLAIMER)
                .build();
    }

    private List<HoldingAllocationDto> loadValidHoldings(String userId) {
        List<PortfolioHolding> entities = holdingRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return entities.stream()
                .map(this::toAllocationDto)
                .filter(Objects::nonNull)
                .toList();
    }

    private HoldingAllocationDto toAllocationDto(PortfolioHolding holding) {
        if (holding == null || holding.getStock() == null
                || holding.getQuantity() <= 0
                || holding.getBuyPrice() == null
                || holding.getBuyPrice().compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Skipping invalid holding record: {}", holding != null ? holding.getId() : "null");
            return null;
        }

        Stock stock = holding.getStock();
        StockPriceDto priceDto = marketPriceService.getLivePrice(stock);
        boolean priceAvailable = priceDto != null && priceDto.getPrice() != null
                && priceDto.getPrice().compareTo(BigDecimal.ZERO) > 0;

        BigDecimal currentPrice = priceAvailable
                ? priceDto.getPrice().setScale(2, RoundingMode.HALF_UP)
                : holding.getBuyPrice().setScale(2, RoundingMode.HALF_UP);

        BigDecimal qty = BigDecimal.valueOf(holding.getQuantity());
        BigDecimal invested = holding.getBuyPrice().multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal marketValue = currentPrice.multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gainLoss = marketValue.subtract(invested).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gainLossPct = invested.compareTo(BigDecimal.ZERO) > 0
                ? gainLoss.multiply(BigDecimal.valueOf(100)).divide(invested, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return HoldingAllocationDto.builder()
                .tickerSymbol(stock.getTickerSymbol())
                .companyName(stock.getCompanyName())
                .quantity(holding.getQuantity())
                .buyPrice(holding.getBuyPrice().setScale(2, RoundingMode.HALF_UP))
                .currentPrice(currentPrice)
                .investedValue(invested)
                .marketValue(marketValue)
                .gainLoss(gainLoss)
                .gainLossPercent(gainLossPct)
                .weightPercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .priceAvailable(priceAvailable)
                .build();
    }

    int calculateHealthScore(int holdingsCount, BigDecimal largestWeightPct, BigDecimal totalReturnPct) {
        // 1. Diversification score (0 - 40): 1 holding = 5, 2 = 15, 3 = 25, 4 = 32, 5+ = 40
        int diversificationScore;
        if (holdingsCount >= 5) {
            diversificationScore = 40;
        } else if (holdingsCount == 4) {
            diversificationScore = 32;
        } else if (holdingsCount == 3) {
            diversificationScore = 25;
        } else if (holdingsCount == 2) {
            diversificationScore = 15;
        } else {
            diversificationScore = 5;
        }

        // 2. Concentration score (0 - 40): <= 25% -> 40, 100% -> 0
        double largestWeight = largestWeightPct.doubleValue();
        int concentrationScore;
        if (largestWeight <= 25.0) {
            concentrationScore = 40;
        } else if (largestWeight >= 100.0) {
            concentrationScore = 0;
        } else {
            concentrationScore = (int) Math.round(40.0 * (100.0 - largestWeight) / 75.0);
        }

        // 3. Performance score (0 - 20): 0% -> 10, +25%+ -> 20, -25%- -> 0
        double ret = totalReturnPct.doubleValue();
        int performanceScore = (int) Math.round(Math.max(0.0, Math.min(20.0, 10.0 + (ret / 2.5))));

        return Math.max(0, Math.min(100, diversificationScore + concentrationScore + performanceScore));
    }

    private String resolveProfileLabel(int score) {
        if (score >= 75) {
            return "Indicative profile: well diversified";
        } else if (score >= 50) {
            return "Indicative profile: moderately diversified";
        }
        return "Indicative profile: concentrated";
    }

    private List<String> buildObservations(List<HoldingAllocationDto> holdings,
                                           HoldingAllocationDto largest,
                                           BigDecimal totalReturnPct) {
        List<String> observations = new ArrayList<>();

        if (largest.getWeightPercent().compareTo(BigDecimal.valueOf(50)) > 0) {
            observations.add(String.format(
                    "High concentration: %s represents %.1f%% of portfolio value.",
                    largest.getTickerSymbol(), largest.getWeightPercent()));
        } else {
            observations.add(String.format(
                    "Largest position is %s at %.1f%% of portfolio value.",
                    largest.getTickerSymbol(), largest.getWeightPercent()));
        }

        if (holdings.size() < 4) {
            observations.add("The portfolio has fewer than four holdings; the number of positions is limited.");
        } else {
            observations.add(String.format(
                    "The portfolio holds %d positions, providing broader spread across stocks.",
                    holdings.size()));
        }

        long unavailableCount = holdings.stream().filter(h -> !h.isPriceAvailable()).count();
        if (unavailableCount > 0) {
            observations.add(String.format(
                    "Live market price was unavailable for %d holding(s); buy price was used as fallback.",
                    unavailableCount));
        }

        observations.add(String.format(
                "Current unrealized return is %.2f%%. Past performance does not predict future results.",
                totalReturnPct));

        return observations;
    }
}
