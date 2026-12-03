package com.portfolio.controller;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.service.LivePriceStreamService;
import com.portfolio.service.StockService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;
    private final LivePriceStreamService livePriceStreamService;

    public StockController(StockService stockService, LivePriceStreamService livePriceStreamService) {
        this.stockService = stockService;
        this.livePriceStreamService = livePriceStreamService;
    }

    @GetMapping
    public ResponseEntity<List<Stock>> getAllStocks() {
        return ResponseEntity.ok(stockService.getAllStocks());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Stock>> searchStocks(@RequestParam(name = "q", required = false) String query) {
        return ResponseEntity.ok(stockService.searchStocks(query));
    }

    @GetMapping("/prices")
    public ResponseEntity<List<StockPriceDto>> getNse50Prices() {
        return ResponseEntity.ok(stockService.getNse50LivePrices());
    }

    @GetMapping(value = "/prices/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNse50Prices() {
        return livePriceStreamService.subscribe();
    }

    @GetMapping("/{ticker}")
    public ResponseEntity<StockPriceDto> getStockPrice(@PathVariable String ticker) {
        return ResponseEntity.ok(stockService.getLivePriceForTicker(ticker));
    }
}
