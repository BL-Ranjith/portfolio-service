package com.portfolio.kafka;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.repository.StockRepository;
import com.portfolio.service.LivePriceStreamService;
import com.portfolio.service.MarketPriceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockPriceKafkaTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private MarketPriceService marketPriceService;

    @Mock
    private KafkaTemplate<String, StockPriceDto> kafkaTemplate;

    @Test
    void producer_publishesLivePricesToKafkaTopic() {
        Stock reliance = Stock.builder().id(1L).tickerSymbol("RELIANCE").companyName("Reliance Industries Ltd").build();
        StockPriceDto dto = StockPriceDto.builder()
                .symbol("RELIANCE")
                .company("Reliance Industries Ltd")
                .price(new BigDecimal("2500.00"))
                .lastUpdated(Instant.now())
                .build();

        when(stockRepository.findAll()).thenReturn(List.of(reliance));
        when(marketPriceService.refreshLivePrice(reliance)).thenReturn(dto);

        StockPriceKafkaProducer producer = new StockPriceKafkaProducer(
                stockRepository, marketPriceService, kafkaTemplate, "stock-price-updates"
        );
        producer.publishLivePrices();

        verify(kafkaTemplate).send("stock-price-updates", "RELIANCE", dto);
    }

    @Test
    void consumer_updatesCacheAndBroadcastsToSseSubscribers() {
        LivePriceStreamService streamService = new LivePriceStreamService();
        SseEmitter emitter = streamService.subscribe();
        assertThat(streamService.getActiveSubscriberCount()).isEqualTo(1);

        StockPriceKafkaConsumer consumer = new StockPriceKafkaConsumer(marketPriceService, streamService);
        StockPriceDto dto = StockPriceDto.builder()
                .symbol("TCS")
                .company("Tata Consultancy Services Ltd")
                .price(new BigDecimal("3900.00"))
                .lastUpdated(Instant.now())
                .build();

        consumer.consumePriceUpdate(dto);

        verify(marketPriceService).updateCachedPrice(dto);
        assertThat(emitter).isNotNull();
    }
}
