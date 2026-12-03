package com.portfolio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MarketPriceService {

    private static final Logger log = LoggerFactory.getLogger(MarketPriceService.class);

    private static final Duration CACHE_TTL = Duration.ofSeconds(5);
    private final RestClient restClient;
    private final Map<String, StockPriceDto> priceCache = new ConcurrentHashMap<>();

    public MarketPriceService() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder()
                .baseUrl("https://query1.finance.yahoo.com")
                .requestFactory(requestFactory)
                .defaultHeader("User-Agent", "Mozilla/5.0")
                .build();
    }

    public StockPriceDto getLivePrice(Stock stock) {
        String ticker = stock.getTickerSymbol();
        StockPriceDto cached = priceCache.get(ticker);
        if (cached != null && cached.getLastUpdated() != null
                && Duration.between(cached.getLastUpdated(), Instant.now()).compareTo(CACHE_TTL) < 0) {
            return cached;
        }

        StockPriceDto fetched = fetchFromYahooFinance(stock);
        priceCache.put(ticker, fetched);
        return fetched;
    }

    public StockPriceDto refreshLivePrice(Stock stock) {
        StockPriceDto fetched = fetchFromYahooFinance(stock);
        priceCache.put(stock.getTickerSymbol(), fetched);
        return fetched;
    }

    public void updateCachedPrice(StockPriceDto dto) {
        if (dto != null && dto.getSymbol() != null) {
            priceCache.put(dto.getSymbol().toUpperCase(), dto);
        }
    }

    protected StockPriceDto fetchFromYahooFinance(Stock stock) {
        String yahooSymbol = stock.getTickerSymbol() + ".NS";
        try {
            JsonNode root = restClient.get()
                    .uri("/v8/finance/chart/{symbol}?interval=1d&range=1d", yahooSymbol)
                    .retrieve()
                    .body(JsonNode.class);

            if (root != null && root.has("chart") && root.get("chart").has("result")) {
                JsonNode result = root.get("chart").get("result").get(0);
                JsonNode meta = result.get("meta");
                double price = meta.path("regularMarketPrice").asDouble(0.0);
                double prevClose = meta.path("chartPreviousClose").asDouble(price);

                if (price > 0) {
                    BigDecimal currentPrice = BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal previousClose = BigDecimal.valueOf(prevClose).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal change = currentPrice.subtract(previousClose).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal changePct = previousClose.compareTo(BigDecimal.ZERO) > 0
                            ? change.multiply(BigDecimal.valueOf(100)).divide(previousClose, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    return StockPriceDto.builder()
                            .symbol(stock.getTickerSymbol())
                            .company(stock.getCompanyName())
                            .exchange(stock.getExchange())
                            .price(currentPrice)
                            .previousClose(previousClose)
                            .priceChange(change)
                            .change(changePct)
                            .lastUpdated(Instant.now())
                            .build();
                }
            }
        } catch (Exception e) {
            log.debug("Yahoo Finance fetch failed for {}: {}", yahooSymbol, e.getMessage());
        }

        return fallbackPrice(stock);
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
