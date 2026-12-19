package com.portfolio.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class StockPriceDto {
    private String symbol;
    private String company;
    private String exchange;
    private BigDecimal price;
    private BigDecimal previousClose;
    private BigDecimal priceChange;
    private BigDecimal change;
    private Instant lastUpdated;
    private String source;

    public StockPriceDto() {
    }

    public StockPriceDto(String symbol, String company, String exchange, BigDecimal price,
                         BigDecimal previousClose, BigDecimal priceChange, BigDecimal change, Instant lastUpdated) {
        this.symbol = symbol;
        this.company = company;
        this.exchange = exchange != null ? exchange : "NSE";
        this.price = price;
        this.previousClose = previousClose;
        this.priceChange = priceChange;
        this.change = change;
        this.lastUpdated = lastUpdated;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getTickerSymbol() {
        return symbol;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getCompanyName() {
        return company;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getCurrentPrice() {
        return price;
    }

    public BigDecimal getPreviousClose() {
        return previousClose;
    }

    public void setPreviousClose(BigDecimal previousClose) {
        this.previousClose = previousClose;
    }

    public BigDecimal getPriceChange() {
        return priceChange;
    }

    public void setPriceChange(BigDecimal priceChange) {
        this.priceChange = priceChange;
    }

    public BigDecimal getChange() {
        return change;
    }

    public void setChange(BigDecimal change) {
        this.change = change;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String symbol;
        private String company;
        private String exchange = "NSE";
        private BigDecimal price;
        private BigDecimal previousClose;
        private BigDecimal priceChange;
        private BigDecimal change;
        private Instant lastUpdated;

        public Builder symbol(String symbol) {
            this.symbol = symbol;
            return this;
        }

        public Builder tickerSymbol(String tickerSymbol) {
            this.symbol = tickerSymbol;
            return this;
        }

        public Builder company(String company) {
            this.company = company;
            return this;
        }

        public Builder companyName(String companyName) {
            this.company = companyName;
            return this;
        }

        public Builder exchange(String exchange) {
            this.exchange = exchange;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder currentPrice(BigDecimal currentPrice) {
            this.price = currentPrice;
            return this;
        }

        public Builder previousClose(BigDecimal previousClose) {
            this.previousClose = previousClose;
            return this;
        }

        public Builder priceChange(BigDecimal priceChange) {
            this.priceChange = priceChange;
            return this;
        }

        public Builder change(BigDecimal change) {
            this.change = change;
            return this;
        }

        public Builder changePercent(BigDecimal changePercent) {
            this.change = changePercent;
            return this;
        }

        public Builder lastUpdated(Instant lastUpdated) {
            this.lastUpdated = lastUpdated;
            return this;
        }

        public StockPriceDto build() {
            return new StockPriceDto(symbol, company, exchange, price, previousClose, priceChange, change, lastUpdated);
        }
    }
}
