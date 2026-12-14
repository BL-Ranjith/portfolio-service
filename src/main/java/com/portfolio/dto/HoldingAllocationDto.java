package com.portfolio.dto;

import java.math.BigDecimal;

public class HoldingAllocationDto {
    private String tickerSymbol;
    private String companyName;
    private int quantity;
    private BigDecimal buyPrice;
    private BigDecimal currentPrice;
    private BigDecimal investedValue;
    private BigDecimal marketValue;
    private BigDecimal gainLoss;
    private BigDecimal gainLossPercent;
    private BigDecimal weightPercent;
    private boolean priceAvailable;

    public HoldingAllocationDto() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getTickerSymbol() { return tickerSymbol; }
    public void setTickerSymbol(String tickerSymbol) { this.tickerSymbol = tickerSymbol; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getBuyPrice() { return buyPrice; }
    public void setBuyPrice(BigDecimal buyPrice) { this.buyPrice = buyPrice; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public BigDecimal getInvestedValue() { return investedValue; }
    public void setInvestedValue(BigDecimal investedValue) { this.investedValue = investedValue; }
    public BigDecimal getMarketValue() { return marketValue; }
    public void setMarketValue(BigDecimal marketValue) { this.marketValue = marketValue; }
    public BigDecimal getGainLoss() { return gainLoss; }
    public void setGainLoss(BigDecimal gainLoss) { this.gainLoss = gainLoss; }
    public BigDecimal getGainLossPercent() { return gainLossPercent; }
    public void setGainLossPercent(BigDecimal gainLossPercent) { this.gainLossPercent = gainLossPercent; }
    public BigDecimal getWeightPercent() { return weightPercent; }
    public void setWeightPercent(BigDecimal weightPercent) { this.weightPercent = weightPercent; }
    public boolean isPriceAvailable() { return priceAvailable; }
    public void setPriceAvailable(boolean priceAvailable) { this.priceAvailable = priceAvailable; }

    public static class Builder {
        private final HoldingAllocationDto dto = new HoldingAllocationDto();
        public Builder tickerSymbol(String v) { dto.setTickerSymbol(v); return this; }
        public Builder companyName(String v) { dto.setCompanyName(v); return this; }
        public Builder quantity(int v) { dto.setQuantity(v); return this; }
        public Builder buyPrice(BigDecimal v) { dto.setBuyPrice(v); return this; }
        public Builder currentPrice(BigDecimal v) { dto.setCurrentPrice(v); return this; }
        public Builder investedValue(BigDecimal v) { dto.setInvestedValue(v); return this; }
        public Builder marketValue(BigDecimal v) { dto.setMarketValue(v); return this; }
        public Builder gainLoss(BigDecimal v) { dto.setGainLoss(v); return this; }
        public Builder gainLossPercent(BigDecimal v) { dto.setGainLossPercent(v); return this; }
        public Builder weightPercent(BigDecimal v) { dto.setWeightPercent(v); return this; }
        public Builder priceAvailable(boolean v) { dto.setPriceAvailable(v); return this; }
        public HoldingAllocationDto build() { return dto; }
    }
}
