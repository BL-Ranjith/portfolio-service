package com.portfolio.dto;

import java.math.BigDecimal;
import java.util.List;

public class PortfolioSummaryResponse {
    private List<HoldingResponse> holdings;
    private BigDecimal totalInvestment;
    private BigDecimal marketValue;
    private BigDecimal gainLoss;
    private BigDecimal gainPct;

    public PortfolioSummaryResponse() {
    }

    public PortfolioSummaryResponse(List<HoldingResponse> holdings, BigDecimal totalInvestment,
                                    BigDecimal marketValue, BigDecimal gainLoss, BigDecimal gainPct) {
        this.holdings = holdings;
        this.totalInvestment = totalInvestment;
        this.marketValue = marketValue;
        this.gainLoss = gainLoss;
        this.gainPct = gainPct;
    }

    public List<HoldingResponse> getHoldings() {
        return holdings;
    }

    public void setHoldings(List<HoldingResponse> holdings) {
        this.holdings = holdings;
    }

    public BigDecimal getTotalInvestment() {
        return totalInvestment;
    }

    public void setTotalInvestment(BigDecimal totalInvestment) {
        this.totalInvestment = totalInvestment;
    }

    public BigDecimal getTotalInvestedValue() {
        return totalInvestment;
    }

    public BigDecimal getTotalInvestedAmount() {
        return totalInvestment;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public BigDecimal getTotalCurrentValue() {
        return marketValue;
    }

    public BigDecimal getCurrentValuation() {
        return marketValue;
    }

    public BigDecimal getOverallCurrentValuation() {
        return marketValue;
    }

    public BigDecimal getGainLoss() {
        return gainLoss;
    }

    public void setGainLoss(BigDecimal gainLoss) {
        this.gainLoss = gainLoss;
    }

    public BigDecimal getTotalGainLoss() {
        return gainLoss;
    }

    public BigDecimal getOverallGainLoss() {
        return gainLoss;
    }

    public BigDecimal getOverallGainOrLossAmount() {
        return gainLoss;
    }

    public BigDecimal getGainPct() {
        return gainPct;
    }

    public void setGainPct(BigDecimal gainPct) {
        this.gainPct = gainPct;
    }

    public BigDecimal getTotalGainLossPercent() {
        return gainPct;
    }

    public BigDecimal getOverallGainLossPercent() {
        return gainPct;
    }

    public BigDecimal getOverallGainOrLossPercent() {
        return gainPct;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private List<HoldingResponse> holdings;
        private BigDecimal totalInvestment;
        private BigDecimal marketValue;
        private BigDecimal gainLoss;
        private BigDecimal gainPct;

        public Builder holdings(List<HoldingResponse> holdings) {
            this.holdings = holdings;
            return this;
        }

        public Builder totalInvestment(BigDecimal totalInvestment) {
            this.totalInvestment = totalInvestment;
            return this;
        }

        public Builder totalInvestedValue(BigDecimal totalInvestedValue) {
            this.totalInvestment = totalInvestedValue;
            return this;
        }

        public Builder marketValue(BigDecimal marketValue) {
            this.marketValue = marketValue;
            return this;
        }

        public Builder totalCurrentValue(BigDecimal totalCurrentValue) {
            this.marketValue = totalCurrentValue;
            return this;
        }

        public Builder gainLoss(BigDecimal gainLoss) {
            this.gainLoss = gainLoss;
            return this;
        }

        public Builder totalGainLoss(BigDecimal totalGainLoss) {
            this.gainLoss = totalGainLoss;
            return this;
        }

        public Builder gainPct(BigDecimal gainPct) {
            this.gainPct = gainPct;
            return this;
        }

        public Builder totalGainLossPercent(BigDecimal totalGainLossPercent) {
            this.gainPct = totalGainLossPercent;
            return this;
        }

        public PortfolioSummaryResponse build() {
            return new PortfolioSummaryResponse(holdings, totalInvestment, marketValue, gainLoss, gainPct);
        }
    }
}
