package com.portfolio.kafka;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.repository.StockRepository;
import com.portfolio.service.MarketPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = {"app.kafka.enabled", "app.kafka.producer.enabled"}, havingValue = "true")
public class StockPriceKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(StockPriceKafkaProducer.class);

    private final StockRepository stockRepository;
    private final MarketPriceService marketPriceService;
    private final KafkaTemplate<String, StockPriceDto> kafkaTemplate;
    private final String topicName;

    public StockPriceKafkaProducer(
            StockRepository stockRepository,
            MarketPriceService marketPriceService,
            KafkaTemplate<String, StockPriceDto> kafkaTemplate,
            @Value("${app.kafka.topic.stock-prices:stock-price-updates}") String topicName
    ) {
        this.stockRepository = stockRepository;
        this.marketPriceService = marketPriceService;
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    @Scheduled(fixedRateString = "${app.kafka.poll-interval-ms:5000}")
    public void publishLivePrices() {
        List<Stock> stocks = stockRepository.findAll();
        if (stocks.isEmpty()) {
            return;
        }
        List<StockPriceDto> updates = stocks.parallelStream()
                .map(marketPriceService::refreshLivePrice)
                .toList();

        for (StockPriceDto dto : updates) {
            try {
                kafkaTemplate.send(topicName, dto.getSymbol(), dto);
            } catch (Exception ex) {
                log.warn("Kafka broker unavailable while publishing {}: {}", dto.getSymbol(), ex.getMessage());
                break;
            }
        }
        log.debug("Published {} stock price updates to Kafka topic '{}'", updates.size(), topicName);
    }
}
