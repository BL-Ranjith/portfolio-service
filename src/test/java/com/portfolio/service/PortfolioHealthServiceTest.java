package com.portfolio.service;

import com.portfolio.dto.PortfolioHealthResponse;
import com.portfolio.dto.StockPriceDto;
import com.portfolio.dto.WhatIfScenarioRequest;
import com.portfolio.dto.WhatIfScenarioResponse;
import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import com.portfolio.repository.PortfolioHoldingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioHealthServiceTest {

    @Mock
    private PortfolioHoldingRepository holdingRepository;

    @Mock
    private MarketPriceService marketPriceService;

    @InjectMocks
    private PortfolioHealthService healthService;

    @Test
    void analyzePortfolioHealth_emptyPortfolio_returnsZeroScore() {
        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("user1")).thenReturn(List.of());

        PortfolioHealthResponse response = healthService.analyzePortfolioHealth("user1");

        assertEquals(0, response.getHealthScore());
        assertEquals("Empty portfolio", response.getProfileLabel());
        assertEquals(0, response.getHoldingsCount());
        assertTrue(response.getAllocations().isEmpty());
        assertFalse(response.getObservations().isEmpty());
    }

    @Test
    void analyzePortfolioHealth_singleConcentratedHolding_returnsLowScoreAndObservations() {
        Stock reliance = Stock.builder().id(1L).tickerSymbol("RELIANCE").companyName("Reliance Industries Ltd").build();
        PortfolioHolding holding = PortfolioHolding.builder()
                .id(10L).userId("user1").stock(reliance).quantity(10).buyPrice(new BigDecimal("2450.00")).build();

        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("user1")).thenReturn(List.of(holding));
        when(marketPriceService.getLivePrice(reliance)).thenReturn(
                StockPriceDto.builder().symbol("RELIANCE").price(new BigDecimal("1944.38")).build());

        PortfolioHealthResponse response = healthService.analyzePortfolioHealth("user1");

        assertEquals(1, response.getHoldingsCount());
        assertEquals("RELIANCE", response.getLargestHoldingSymbol());
        assertEquals(new BigDecimal("100.00"), response.getLargestHoldingWeightPercent());
        assertEquals(new BigDecimal("24500.00"), response.getTotalInvestedValue());
        assertEquals(new BigDecimal("19443.80"), response.getTotalCurrentValue());
        assertEquals(new BigDecimal("-20.64"), response.getTotalGainLossPercent());
        assertTrue(response.getHealthScore() < 30);
        assertTrue(response.getObservations().stream().anyMatch(o -> o.contains("High concentration")));
        assertTrue(response.getObservations().stream().anyMatch(o -> o.contains("fewer than four holdings")));
    }

    @Test
    void analyzePortfolioHealth_diversifiedPortfolio_calculatesWeightsAndHigherScore() {
        Stock s1 = Stock.builder().id(1L).tickerSymbol("TCS").companyName("TCS Ltd").build();
        Stock s2 = Stock.builder().id(2L).tickerSymbol("INFY").companyName("Infosys Ltd").build();
        Stock s3 = Stock.builder().id(3L).tickerSymbol("ITC").companyName("ITC Ltd").build();
        Stock s4 = Stock.builder().id(4L).tickerSymbol("HDFCBANK").companyName("HDFC Bank Ltd").build();
        Stock s5 = Stock.builder().id(5L).tickerSymbol("SBIN").companyName("SBI").build();

        List<PortfolioHolding> holdings = List.of(
                PortfolioHolding.builder().id(1L).userId("u1").stock(s1).quantity(10).buyPrice(new BigDecimal("100.00")).build(),
                PortfolioHolding.builder().id(2L).userId("u1").stock(s2).quantity(10).buyPrice(new BigDecimal("100.00")).build(),
                PortfolioHolding.builder().id(3L).userId("u1").stock(s3).quantity(10).buyPrice(new BigDecimal("100.00")).build(),
                PortfolioHolding.builder().id(4L).userId("u1").stock(s4).quantity(10).buyPrice(new BigDecimal("100.00")).build(),
                PortfolioHolding.builder().id(5L).userId("u1").stock(s5).quantity(10).buyPrice(new BigDecimal("100.00")).build()
        );

        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("u1")).thenReturn(holdings);
        for (Stock s : List.of(s1, s2, s3, s4, s5)) {
            when(marketPriceService.getLivePrice(s)).thenReturn(
                    StockPriceDto.builder().symbol(s.getTickerSymbol()).price(new BigDecimal("110.00")).build());
        }

        PortfolioHealthResponse response = healthService.analyzePortfolioHealth("u1");

        assertEquals(5, response.getHoldingsCount());
        assertEquals(new BigDecimal("20.00"), response.getLargestHoldingWeightPercent());
        assertEquals(new BigDecimal("10.00"), response.getTotalGainLossPercent());
        assertTrue(response.getHealthScore() >= 75);
        assertEquals("Indicative profile: well diversified", response.getProfileLabel());
    }

    @Test
    void analyzePortfolioHealth_unavailablePriceAndInvalidHolding_handledGracefully() {
        Stock validStock = Stock.builder().id(1L).tickerSymbol("WIPRO").companyName("Wipro Ltd").build();
        PortfolioHolding valid = PortfolioHolding.builder()
                .id(1L).userId("u1").stock(validStock).quantity(5).buyPrice(new BigDecimal("200.00")).build();
        PortfolioHolding invalid = PortfolioHolding.builder()
                .id(2L).userId("u1").stock(validStock).quantity(0).buyPrice(new BigDecimal("200.00")).build();

        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("u1")).thenReturn(List.of(valid, invalid));
        when(marketPriceService.getLivePrice(validStock)).thenReturn(null);

        PortfolioHealthResponse response = healthService.analyzePortfolioHealth("u1");

        assertEquals(1, response.getHoldingsCount());
        assertEquals(new BigDecimal("1000.00"), response.getTotalCurrentValue());
        assertFalse(response.getAllocations().get(0).isPriceAvailable());
        assertTrue(response.getObservations().stream().anyMatch(o -> o.contains("unavailable")));
    }

    @Test
    void simulateWhatIf_entirePortfolio_calculatesImpactAndReturn() {
        Stock reliance = Stock.builder().id(1L).tickerSymbol("RELIANCE").companyName("Reliance").build();
        PortfolioHolding holding = PortfolioHolding.builder()
                .id(1L).userId("u1").stock(reliance).quantity(10).buyPrice(new BigDecimal("2450.00")).build();

        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("u1")).thenReturn(List.of(holding));
        when(marketPriceService.getLivePrice(reliance)).thenReturn(
                StockPriceDto.builder().symbol("RELIANCE").price(new BigDecimal("1944.38")).build());

        WhatIfScenarioRequest req = WhatIfScenarioRequest.builder()
                .scope("ALL")
                .percentageChange(new BigDecimal("-5"))
                .build();

        WhatIfScenarioResponse res = healthService.simulateWhatIf("u1", req);

        assertEquals(new BigDecimal("19443.80"), res.getCurrentValue());
        assertEquals(new BigDecimal("18471.61"), res.getEstimatedValue());
        assertEquals(new BigDecimal("-972.19"), res.getEstimatedImpact());
        assertEquals(new BigDecimal("-24.61"), res.getEstimatedReturnPercent());
    }

    @Test
    void simulateWhatIf_specificTicker_updatesOnlyTargetHolding() {
        Stock tcs = Stock.builder().id(1L).tickerSymbol("TCS").companyName("TCS").build();
        Stock infy = Stock.builder().id(2L).tickerSymbol("INFY").companyName("INFY").build();

        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("u1")).thenReturn(List.of(
                PortfolioHolding.builder().id(1L).userId("u1").stock(tcs).quantity(10).buyPrice(new BigDecimal("100.00")).build(),
                PortfolioHolding.builder().id(2L).userId("u1").stock(infy).quantity(10).buyPrice(new BigDecimal("100.00")).build()
        ));
        when(marketPriceService.getLivePrice(tcs)).thenReturn(
                StockPriceDto.builder().symbol("TCS").price(new BigDecimal("100.00")).build());
        when(marketPriceService.getLivePrice(infy)).thenReturn(
                StockPriceDto.builder().symbol("INFY").price(new BigDecimal("100.00")).build());

        WhatIfScenarioRequest req = WhatIfScenarioRequest.builder()
                .scope("TCS")
                .percentageChange(new BigDecimal("10"))
                .build();

        WhatIfScenarioResponse res = healthService.simulateWhatIf("u1", req);

        assertEquals(new BigDecimal("2000.00"), res.getCurrentValue());
        assertEquals(new BigDecimal("2100.00"), res.getEstimatedValue());
        assertEquals(new BigDecimal("100.00"), res.getEstimatedImpact());
        assertEquals(new BigDecimal("5.00"), res.getEstimatedReturnPercent());
    }

    @Test
    void simulateWhatIf_unknownTicker_throwsIllegalArgumentException() {
        Stock tcs = Stock.builder().id(1L).tickerSymbol("TCS").companyName("TCS").build();
        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("u1")).thenReturn(List.of(
                PortfolioHolding.builder().id(1L).userId("u1").stock(tcs).quantity(10).buyPrice(new BigDecimal("100.00")).build()
        ));
        when(marketPriceService.getLivePrice(tcs)).thenReturn(
                StockPriceDto.builder().symbol("TCS").price(new BigDecimal("100.00")).build());

        WhatIfScenarioRequest req = WhatIfScenarioRequest.builder()
                .scope("UNKNOWN")
                .percentageChange(new BigDecimal("10"))
                .build();

        assertThrows(IllegalArgumentException.class, () -> healthService.simulateWhatIf("u1", req));
    }
}
