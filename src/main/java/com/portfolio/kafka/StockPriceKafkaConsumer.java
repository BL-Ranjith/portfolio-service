package com.portfolio.kafka;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.service.LivePriceStreamService;
import com.portfolio.service.MarketPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = {"app.kafka.enabled", "app.kafka.consumer.enabled"}, havingValue = "true")
public class StockPriceKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(StockPriceKafkaConsumer.class);

    private final MarketPriceService marketPriceService;
    private final LivePriceStreamService livePriceStreamService;

    public StockPriceKafkaConsumer(
            MarketPriceService marketPriceService,
            LivePriceStreamService livePriceStreamService
    ) {
        this.marketPriceService = marketPriceService;
        this.livePriceStreamService = livePriceStreamService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.stock-prices:stock-price-updates}",
            groupId = "${spring.kafka.consumer.group-id:portfolio-service-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumePriceUpdate(StockPriceDto priceUpdate) {
        if (priceUpdate == null || priceUpdate.getSymbol() == null) {
            return;
        }
        if (priceUpdate.getSource() == null) {
            priceUpdate.setSource("LIVE");
        }
        marketPriceService.updateCachedPrice(priceUpdate);
        livePriceStreamService.broadcastPrice(priceUpdate);
        log.debug("Consumed Kafka price update for {}: {}", priceUpdate.getSymbol(), priceUpdate.getPrice());
    }

    @KafkaListener(
            topics = "${app.kafka.topic.simulated-prices:simulated-price-updates}",
            groupId = "${spring.kafka.consumer.group-id:portfolio-service-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeSimulatedPriceUpdate(StockPriceDto priceUpdate) {
        if (priceUpdate == null || priceUpdate.getSymbol() == null) {
            return;
        }
        priceUpdate.setSource("SIMULATED");
        livePriceStreamService.broadcastPrice(priceUpdate);
        log.debug("Consumed Kafka SIMULATED price update for {}: {}", priceUpdate.getSymbol(), priceUpdate.getPrice());
    }
}
