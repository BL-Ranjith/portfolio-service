package com.portfolio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MarketPriceService {

    private static final Logger log = LoggerFactory.getLogger(MarketPriceService.class);

    private static final Duration CACHE_TTL = Duration.ofSeconds(10);
    private final RestClient yahooClient;
    private final Map<String, StockPriceDto> priceCache = new ConcurrentHashMap<>();

    public MarketPriceService(@Value("${app.simulator.url:http://localhost:8084}") String simulatorUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(4));
        this.yahooClient = RestClient.builder()
                .baseUrl("https://query1.finance.yahoo.com")
                .defaultHeader("User-Agent", "Mozilla/5.0")
                .requestFactory(requestFactory)
                .build();
    }

    public StockPriceDto getLivePrice(Stock stock) {
        String ticker = stock.getTickerSymbol().toUpperCase();
        StockPriceDto cached = priceCache.get(ticker);
        if (cached != null && cached.getLastUpdated() != null
                && Duration.between(cached.getLastUpdated(), Instant.now()).compareTo(CACHE_TTL) < 0) {
            return cached;
        }
        return refreshLivePrice(stock);
    }

    public StockPriceDto refreshLivePrice(Stock stock) {
        String ticker = stock.getTickerSymbol().toUpperCase();
        try {
            JsonNode root = yahooClient.get()
                    .uri("/v8/finance/chart/{symbol}.NS?interval=1d&range=2d", ticker)
                    .retrieve()
                    .body(JsonNode.class);
            if (root != null) {
                JsonNode meta = root.path("chart").path("result").path(0).path("meta");
                double regularPrice = meta.path("regularMarketPrice").asDouble(0.0);
                double prevClose = meta.path("chartPreviousClose").asDouble(regularPrice);
                if (regularPrice > 0) {
                    BigDecimal price = BigDecimal.valueOf(regularPrice).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal prev = BigDecimal.valueOf(prevClose > 0 ? prevClose : regularPrice).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal priceChange = price.subtract(prev).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal changePct = prev.compareTo(BigDecimal.ZERO) > 0
                            ? priceChange.multiply(BigDecimal.valueOf(100)).divide(prev, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                    StockPriceDto dto = StockPriceDto.builder()
                            .symbol(stock.getTickerSymbol())
                            .company(stock.getCompanyName())
                            .exchange(stock.getExchange())
                            .price(price)
                            .previousClose(prev)
                            .priceChange(priceChange)
                            .change(changePct)
                            .lastUpdated(Instant.now())
                            .build();
                    priceCache.put(ticker, dto);
                    return dto;
                }
            }
        } catch (Exception e) {
            log.debug("Yahoo Finance fetch failed for {}: {}", ticker, e.getMessage());
        }
        StockPriceDto existing = priceCache.get(ticker);
        if (existing != null) {
            return existing;
        }
        StockPriceDto fallback = fallbackPrice(stock);
        priceCache.put(ticker, fallback);
        return fallback;
    }

    public void updateCachedPrice(StockPriceDto dto) {
        if (dto != null && dto.getSymbol() != null) {
            priceCache.put(dto.getSymbol().toUpperCase(), dto);
        }
    }

    private StockPriceDto fallbackPrice(Stock stock) {
        int hash = Math.abs(stock.getTickerSymbol().hashCode());
        BigDecimal base = BigDecimal.valueOf(500 + (hash % 3500)).setScale(2, RoundingMode.HALF_UP);
        return StockPriceDto.builder()
                .symbol(stock.getTickerSymbol())
                .company(stock.getCompanyName())
                .exchange(stock.getExchange())
                .price(base)
                .previousClose(base)
                .priceChange(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .change(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .lastUpdated(Instant.now())
                .build();
    }
}
