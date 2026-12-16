package com.portfolio.controller;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.service.LivePriceStreamService;
import com.portfolio.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@Tag(name = "Stocks", description = "Master stock list, search, and live NSE 50 price feeds")
@SecurityRequirement(name = "bearerAuth")
public class StockController {

    private final StockService stockService;
    private final LivePriceStreamService livePriceStreamService;

    public StockController(StockService stockService, LivePriceStreamService livePriceStreamService) {
        this.stockService = stockService;
        this.livePriceStreamService = livePriceStreamService;
    }

    @Operation(summary = "Get all stocks", description = "Returns the complete master list of valid stocks")
    @ApiResponse(responseCode = "200", description = "List of stocks returned")
    @GetMapping
    public ResponseEntity<List<Stock>> getAllStocks() {
        return ResponseEntity.ok(stockService.getAllStocks());
    }

    @Operation(summary = "Search stocks", description = "Searches stocks by company name or ticker symbol")
    @ApiResponse(responseCode = "200", description = "Matching stocks returned")
    @GetMapping("/search")
    public ResponseEntity<List<Stock>> searchStocks(
            @Parameter(description = "Search query for company name or ticker") @RequestParam(name = "q", required = false) String query) {
        return ResponseEntity.ok(stockService.searchStocks(query));
    }

    @Operation(summary = "Get NSE 50 live prices", description = "Returns the latest prices for all NSE 50 stocks")
    @ApiResponse(responseCode = "200", description = "Live stock prices returned")
    @GetMapping("/prices")
    public ResponseEntity<List<StockPriceDto>> getNse50Prices() {
        return ResponseEntity.ok(stockService.getNse50LivePrices());
    }

    @Operation(summary = "Stream NSE 50 live prices", description = "Server-Sent Events (SSE) stream of real-time stock price updates")
    @ApiResponse(responseCode = "200", description = "SSE stream opened")
    @GetMapping(value = "/prices/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNse50Prices() {
        return livePriceStreamService.subscribe();
    }

    @Operation(summary = "Get stock price by ticker", description = "Returns the latest price for a specific stock ticker")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock price returned"),
            @ApiResponse(responseCode = "404", description = "Ticker not found")
    })
    @GetMapping("/{ticker}")
    public ResponseEntity<StockPriceDto> getStockPrice(
            @Parameter(description = "Stock ticker symbol (e.g. RELIANCE)") @PathVariable String ticker) {
        return ResponseEntity.ok(stockService.getLivePriceForTicker(ticker));
    }
}
