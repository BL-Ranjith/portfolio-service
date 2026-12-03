package com.portfolio.service;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.repository.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Fallback live-price SSE broadcaster when Kafka is disabled (app.kafka.enabled=false).
 * Only fetches prices when at least one browser client is subscribed to /api/stocks/prices/stream.
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class LivePriceFallbackScheduler {

    private static final Logger log = LoggerFactory.getLogger(LivePriceFallbackScheduler.class);

    private final StockRepository stockRepository;
    private final MarketPriceService marketPriceService;
    private final LivePriceStreamService livePriceStreamService;

    public LivePriceFallbackScheduler(
            StockRepository stockRepository,
            MarketPriceService marketPriceService,
            LivePriceStreamService livePriceStreamService
    ) {
        this.stockRepository = stockRepository;
        this.marketPriceService = marketPriceService;
        this.livePriceStreamService = livePriceStreamService;
    }

    @Scheduled(fixedRateString = "${app.kafka.poll-interval-ms:5000}")
    public void broadcastWhenSubscribed() {
        if (livePriceStreamService.getActiveSubscriberCount() == 0) {
            return;
        }
        List<Stock> stocks = stockRepository.findAll();
        if (stocks.isEmpty()) {
            return;
        }
        List<StockPriceDto> updates = stocks.parallelStream()
                .map(marketPriceService::refreshLivePrice)
                .toList();
        updates.forEach(livePriceStreamService::broadcastPrice);
        log.debug("Broadcasted {} live price updates via SSE fallback", updates.size());
    }
}
