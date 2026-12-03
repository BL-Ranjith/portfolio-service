package com.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stocks", indexes = {
        @Index(name = "idx_stock_ticker", columnList = "ticker_symbol", unique = true),
        @Index(name = "idx_stock_company", columnList = "company_name")
})
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticker_symbol", nullable = false, unique = true, length = 30)
    private String tickerSymbol;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(name = "exchange", nullable = false, length = 20)
    private String exchange = "NSE";

    @Column(name = "sector", length = 80)
    private String sector;

    public Stock() {
    }

    public Stock(Long id, String tickerSymbol, String companyName, String exchange, String sector) {
        this.id = id;
        this.tickerSymbol = tickerSymbol;
        this.companyName = companyName;
        this.exchange = exchange != null ? exchange : "NSE";
        this.sector = sector;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String tickerSymbol;
        private String companyName;
        private String exchange = "NSE";
        private String sector;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder tickerSymbol(String tickerSymbol) {
            this.tickerSymbol = tickerSymbol;
            return this;
        }

        public Builder companyName(String companyName) {
            this.companyName = companyName;
            return this;
        }

        public Builder exchange(String exchange) {
            this.exchange = exchange;
            return this;
        }

        public Builder sector(String sector) {
            this.sector = sector;
            return this;
        }

        public Stock build() {
            return new Stock(id, tickerSymbol, companyName, exchange, sector);
        }
    }
}
