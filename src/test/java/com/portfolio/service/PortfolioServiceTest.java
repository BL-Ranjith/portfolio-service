package com.portfolio.service;

import com.portfolio.dto.*;
import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import com.portfolio.exception.ResourceNotFoundException;
import com.portfolio.repository.PortfolioHoldingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private PortfolioHoldingRepository holdingRepository;

    @Mock
    private StockService stockService;

    @Mock
    private MarketPriceService marketPriceService;

    @InjectMocks
    private PortfolioService portfolioService;

    private Stock reliance;
    private PortfolioHolding holding;

    @BeforeEach
    void setUp() {
        reliance = Stock.builder().id(1L).tickerSymbol("RELIANCE").companyName("Reliance Industries Ltd").build();
        holding = PortfolioHolding.builder()
                .id(10L)
                .userId("user@test.com")
                .stock(reliance)
                .quantity(10)
                .buyPrice(new BigDecimal("2000.00"))
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void getUserPortfolio_computesValuationAndGainLoss() {
        when(holdingRepository.findByUserIdOrderByCreatedAtDesc("user@test.com")).thenReturn(List.of(holding));
        when(marketPriceService.getLivePrice(reliance)).thenReturn(
                StockPriceDto.builder()
                        .tickerSymbol("RELIANCE")
                        .companyName("Reliance Industries Ltd")
                        .currentPrice(new BigDecimal("2500.00"))
                        .build()
        );

        PortfolioSummaryResponse summary = portfolioService.getUserPortfolio("user@test.com");

        assertThat(summary.getHoldings()).hasSize(1);
        assertThat(summary.getTotalInvestedValue()).isEqualByComparingTo("20000.00");
        assertThat(summary.getTotalCurrentValue()).isEqualByComparingTo("25000.00");
        assertThat(summary.getTotalGainLoss()).isEqualByComparingTo("5000.00");
        assertThat(summary.getTotalGainLossPercent()).isEqualByComparingTo("25.00");
    }

    @Test
    void addHolding_newStock_savesHolding() {
        HoldingRequest request = HoldingRequest.builder()
                .tickerSymbol("RELIANCE")
                .quantity(10)
                .buyPrice(new BigDecimal("2000.00"))
                .build();

        when(stockService.resolveValidStock("RELIANCE")).thenReturn(reliance);
        when(holdingRepository.findByUserIdAndStockId("user@test.com", 1L)).thenReturn(Optional.empty());
        when(holdingRepository.save(any(PortfolioHolding.class))).thenReturn(holding);
        when(marketPriceService.getLivePrice(reliance)).thenReturn(
                StockPriceDto.builder().currentPrice(new BigDecimal("2500.00")).build()
        );

        HoldingResponse response = portfolioService.addHolding("user@test.com", request);
        assertThat(response.getTickerSymbol()).isEqualTo("RELIANCE");
        assertThat(response.getQuantity()).isEqualTo(10);
        verify(holdingRepository).save(any(PortfolioHolding.class));
    }

    @Test
    void updateHolding_updatesQuantityAndBuyPrice() {
        UpdateHoldingRequest request = UpdateHoldingRequest.builder()
                .quantity(20)
                .buyPrice(new BigDecimal("2100.00"))
                .build();

        when(holdingRepository.findByIdAndUserId(10L, "user@test.com")).thenReturn(Optional.of(holding));
        when(holdingRepository.save(any(PortfolioHolding.class))).thenReturn(holding);
        when(marketPriceService.getLivePrice(reliance)).thenReturn(
                StockPriceDto.builder().currentPrice(new BigDecimal("2500.00")).build()
        );

        HoldingResponse response = portfolioService.updateHolding("user@test.com", 10L, request);
        assertThat(response.getQuantity()).isEqualTo(20);
        assertThat(response.getBuyPrice()).isEqualByComparingTo("2100.00");
    }

    @Test
    void updateHolding_notFound_throwsException() {
        UpdateHoldingRequest request = new UpdateHoldingRequest(5, new BigDecimal("100.00"));
        when(holdingRepository.findByIdAndUserId(99L, "user@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> portfolioService.updateHolding("user@test.com", 99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteHolding_deletesSuccessfully() {
        when(holdingRepository.findByIdAndUserId(10L, "user@test.com")).thenReturn(Optional.of(holding));
        portfolioService.deleteHolding("user@test.com", 10L);
        verify(holdingRepository).delete(holding);
    }

    @Test
    void deleteAllHoldings_deletesAllForUser() {
        portfolioService.deleteAllHoldings("user@test.com");
        verify(holdingRepository).deleteByUserId("user@test.com");
    }
}
