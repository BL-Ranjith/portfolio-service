package com.portfolio.service;

import com.portfolio.dto.StockPriceDto;
import com.portfolio.entity.Stock;
import com.portfolio.exception.InvalidStockException;
import com.portfolio.repository.StockRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final MarketPriceService marketPriceService;

    public StockService(StockRepository stockRepository, MarketPriceService marketPriceService) {
        this.stockRepository = stockRepository;
        this.marketPriceService = marketPriceService;
    }

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public List<Stock> searchStocks(String query) {
        if (query == null || query.isBlank()) {
            return stockRepository.findAll();
        }
        return stockRepository.searchByQuery(query.trim());
    }

    public Stock resolveValidStock(String tickerOrName) {
        if (tickerOrName == null || tickerOrName.isBlank()) {
            throw new InvalidStockException("Stock ticker or company name must not be empty");
        }
        String normalized = tickerOrName.trim();
        String withoutExchange = normalized.replaceAll("(?i)\\.(NS|BO)$", "");
        return stockRepository.findByTickerSymbolIgnoreCase(withoutExchange)
                .or(() -> stockRepository.findByTickerSymbolIgnoreCase(normalized))
                .or(() -> stockRepository.findByCompanyNameIgnoreCase(normalized))
                .orElseThrow(() -> new InvalidStockException("Invalid stock: '" + normalized + "' is not in the NSE master list"));
    }

    public List<StockPriceDto> getNse50LivePrices() {
        List<Stock> stocks = stockRepository.findAll();
        return stocks.parallelStream()
                .map(marketPriceService::getLivePrice)
                .toList();
    }

    public StockPriceDto getLivePriceForTicker(String ticker) {
        Stock stock = resolveValidStock(ticker);
        return marketPriceService.getLivePrice(stock);
    }
}
