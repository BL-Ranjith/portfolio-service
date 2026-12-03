package com.portfolio.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class HoldingRequest {

    @NotBlank(message = "Stock ticker or name is required")
    @JsonAlias({"tickerSymbol", "symbol", "stock", "stockName", "companyName"})
    private String ticker;

    private String company;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @JsonAlias({"qty", "shares"})
    private Integer quantity;

    @NotNull(message = "Buy price is required")
    @DecimalMin(value = "0.01", message = "Buy price must be greater than 0")
    @JsonAlias({"avgBuyPrice", "buyingPrice", "price"})
    private BigDecimal buyPrice;

    private BigDecimal livePrice;

    public HoldingRequest() {
    }

    public HoldingRequest(String ticker, Integer quantity, BigDecimal buyPrice) {
        this.ticker = ticker;
        this.quantity = quantity;
        this.buyPrice = buyPrice;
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

    public void setTickerSymbol(String tickerSymbol) {
        this.ticker = tickerSymbol;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String ticker;
        private String company;
        private Integer quantity;
        private BigDecimal buyPrice;
        private BigDecimal livePrice;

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

        public HoldingRequest build() {
            HoldingRequest req = new HoldingRequest(ticker, quantity, buyPrice);
            req.setCompany(company);
            req.setLivePrice(livePrice);
            return req;
        }
    }
}
