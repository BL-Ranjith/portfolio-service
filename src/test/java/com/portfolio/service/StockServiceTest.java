package com.portfolio.service;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.exception.InvalidStockException;
import com.portfolio.repository.StockRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private MarketPriceService marketPriceService;

    @InjectMocks
    private StockService stockService;

    private Stock reliance;
    private Stock tcs;

    @BeforeEach
    void setUp() {
        reliance = Stock.builder().id(1L).tickerSymbol("RELIANCE").companyName("Reliance Industries Ltd").build();
        tcs = Stock.builder().id(2L).tickerSymbol("TCS").companyName("Tata Consultancy Services Ltd").build();
    }

    @Test
    void getAllStocks_returnsAll() {
        when(stockRepository.findAll()).thenReturn(List.of(reliance, tcs));
        assertThat(stockService.getAllStocks()).hasSize(2);
    }

    @Test
    void searchStocks_withQuery_delegatesToRepository() {
        when(stockRepository.searchByQuery("TCS")).thenReturn(List.of(tcs));
        assertThat(stockService.searchStocks("TCS")).containsExactly(tcs);
    }

    @Test
    void resolveValidStock_byTicker_succeeds() {
        when(stockRepository.findByTickerSymbolIgnoreCase("RELIANCE")).thenReturn(Optional.of(reliance));
        assertThat(stockService.resolveValidStock("RELIANCE")).isEqualTo(reliance);
    }

    @Test
    void resolveValidStock_byCompanyName_succeeds() {
        when(stockRepository.findByTickerSymbolIgnoreCase("Reliance Industries Ltd")).thenReturn(Optional.empty());
        when(stockRepository.findByCompanyNameIgnoreCase("Reliance Industries Ltd")).thenReturn(Optional.of(reliance));
        assertThat(stockService.resolveValidStock("Reliance Industries Ltd")).isEqualTo(reliance);
    }

    @Test
    void resolveValidStock_invalid_throwsException() {
        when(stockRepository.findByTickerSymbolIgnoreCase("UNKNOWN")).thenReturn(Optional.empty());
        when(stockRepository.findByCompanyNameIgnoreCase("UNKNOWN")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stockService.resolveValidStock("UNKNOWN"))
                .isInstanceOf(InvalidStockException.class);
    }

    @Test
    void getNse50LivePrices_returnsPrices() {
        when(stockRepository.findAll()).thenReturn(List.of(reliance));
        StockPriceDto dto = StockPriceDto.builder()
                .tickerSymbol("RELIANCE")
                .companyName("Reliance Industries Ltd")
                .currentPrice(new BigDecimal("2500.00"))
                .lastUpdated(Instant.now())
                .build();
        when(marketPriceService.getLivePrice(reliance)).thenReturn(dto);

        List<StockPriceDto> prices = stockService.getNse50LivePrices();
        assertThat(prices).hasSize(1);
        assertThat(prices.get(0).getCurrentPrice()).isEqualByComparingTo("2500.00");
    }
}
