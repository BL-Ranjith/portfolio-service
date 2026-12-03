package com.portfolio.repository;

import com.portfolio.entity.Stock;

import java.util.List;
import java.util.Optional;

public interface StockRepository {

    Stock save(Stock stock);

    List<Stock> saveAll(List<Stock> stocks);

    long count();

    List<Stock> findAll();

    Optional<Stock> findByTickerSymbolIgnoreCase(String tickerSymbol);

    Optional<Stock> findByCompanyNameIgnoreCase(String companyName);

    List<Stock> searchByQuery(String query);
}
