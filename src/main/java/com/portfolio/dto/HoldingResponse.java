package com.portfolio.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class HoldingResponse {
    private Long id;
    private String ticker;
    private String company;
    private Integer quantity;
    private BigDecimal buyPrice;
    private BigDecimal livePrice;
    private BigDecimal investedValue;
    private BigDecimal marketValue;
    private BigDecimal gainLoss;
    private BigDecimal gainLossPercent;
    private Instant updatedAt;

    public HoldingResponse() {
    }

    public HoldingResponse(Long id, String ticker, String company, Integer quantity,
                           BigDecimal buyPrice, BigDecimal livePrice, BigDecimal investedValue,
                           BigDecimal marketValue, BigDecimal gainLoss, BigDecimal gainLossPercent, Instant updatedAt) {
        this.id = id;
        this.ticker = ticker;
        this.company = company;
        this.quantity = quantity;
        this.buyPrice = buyPrice;
        this.livePrice = livePrice;
        this.investedValue = investedValue;
        this.marketValue = marketValue;
        this.gainLoss = gainLoss;
        this.gainLossPercent = gainLossPercent;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getTickerSymbol() {
        return ticker;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(BigDecimal buyPrice) {
        this.buyPrice = buyPrice;
    }

    public BigDecimal getLivePrice() {
        return livePrice;
    }

    public void setLivePrice(BigDecimal livePrice) {
        this.livePrice = livePrice;
    }

    public BigDecimal getCurrentPrice() {
        return livePrice;
    }

    public BigDecimal getInvestedValue() {
        return investedValue;
    }

    public void setInvestedValue(BigDecimal investedValue) {
        this.investedValue = investedValue;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public BigDecimal getCurrentValue() {
        return marketValue;
    }

    public BigDecimal getGainLoss() {
        return gainLoss;
    }

    public void setGainLoss(BigDecimal gainLoss) {
        this.gainLoss = gainLoss;
    }

    public BigDecimal getGainLossPercent() {
        return gainLossPercent;
    }

    public void setGainLossPercent(BigDecimal gainLossPercent) {
        this.gainLossPercent = gainLossPercent;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String ticker;
        private String company;
        private Integer quantity;
        private BigDecimal buyPrice;
        private BigDecimal livePrice;
        private BigDecimal investedValue;
        private BigDecimal marketValue;
        private BigDecimal gainLoss;
        private BigDecimal gainLossPercent;
        private Instant updatedAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder ticker(String ticker) {
            this.ticker = ticker;
            return this;
        }

        public Builder tickerSymbol(String tickerSymbol) {
            this.ticker = tickerSymbol;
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

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder buyPrice(BigDecimal buyPrice) {
            this.buyPrice = buyPrice;
            return this;
        }

        public Builder livePrice(BigDecimal livePrice) {
            this.livePrice = livePrice;
            return this;
        }

        public Builder currentPrice(BigDecimal currentPrice) {
            this.livePrice = currentPrice;
            return this;
        }

        public Builder investedValue(BigDecimal investedValue) {
            this.investedValue = investedValue;
            return this;
        }

        public Builder marketValue(BigDecimal marketValue) {
            this.marketValue = marketValue;
            return this;
        }

        public Builder currentValue(BigDecimal currentValue) {
            this.marketValue = currentValue;
            return this;
        }

        public Builder gainLoss(BigDecimal gainLoss) {
            this.gainLoss = gainLoss;
            return this;
        }

        public Builder gainLossPercent(BigDecimal gainLossPercent) {
            this.gainLossPercent = gainLossPercent;
            return this;
        }

        public Builder updatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public HoldingResponse build() {
            return new HoldingResponse(id, ticker, company, quantity, buyPrice, livePrice,
                    investedValue, marketValue, gainLoss, gainLossPercent, updatedAt);
        }
    }
}
