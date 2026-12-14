package com.portfolio.dto;

import java.math.BigDecimal;
import java.util.List;

public class PortfolioHealthResponse {
    private int healthScore;
    private String profileLabel;
    private String disclaimer;
    private int holdingsCount;
    private BigDecimal totalInvestedValue;
    private BigDecimal totalCurrentValue;
    private BigDecimal totalGainLoss;
    private BigDecimal totalGainLossPercent;
    private String largestHoldingSymbol;
    private BigDecimal largestHoldingWeightPercent;
    private List<HoldingAllocationDto> allocations;
    private List<String> observations;

    public PortfolioHealthResponse() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getHealthScore() { return healthScore; }
    public void setHealthScore(int healthScore) { this.healthScore = healthScore; }
    public String getProfileLabel() { return profileLabel; }
    public void setProfileLabel(String profileLabel) { this.profileLabel = profileLabel; }
    public String getDisclaimer() { return disclaimer; }
    public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }
    public int getHoldingsCount() { return holdingsCount; }
    public void setHoldingsCount(int holdingsCount) { this.holdingsCount = holdingsCount; }
    public BigDecimal getTotalInvestedValue() { return totalInvestedValue; }
    public void setTotalInvestedValue(BigDecimal totalInvestedValue) { this.totalInvestedValue = totalInvestedValue; }
    public BigDecimal getTotalCurrentValue() { return totalCurrentValue; }
    public void setTotalCurrentValue(BigDecimal totalCurrentValue) { this.totalCurrentValue = totalCurrentValue; }
    public BigDecimal getTotalGainLoss() { return totalGainLoss; }
    public void setTotalGainLoss(BigDecimal totalGainLoss) { this.totalGainLoss = totalGainLoss; }
    public BigDecimal getTotalGainLossPercent() { return totalGainLossPercent; }
    public void setTotalGainLossPercent(BigDecimal totalGainLossPercent) { this.totalGainLossPercent = totalGainLossPercent; }
    public String getLargestHoldingSymbol() { return largestHoldingSymbol; }
    public void setLargestHoldingSymbol(String largestHoldingSymbol) { this.largestHoldingSymbol = largestHoldingSymbol; }
    public BigDecimal getLargestHoldingWeightPercent() { return largestHoldingWeightPercent; }
    public void setLargestHoldingWeightPercent(BigDecimal largestHoldingWeightPercent) { this.largestHoldingWeightPercent = largestHoldingWeightPercent; }
    public List<HoldingAllocationDto> getAllocations() { return allocations; }
    public void setAllocations(List<HoldingAllocationDto> allocations) { this.allocations = allocations; }
    public List<String> getObservations() { return observations; }
    public void setObservations(List<String> observations) { this.observations = observations; }

    public static class Builder {
        private final PortfolioHealthResponse res = new PortfolioHealthResponse();
        public Builder healthScore(int v) { res.setHealthScore(v); return this; }
        public Builder profileLabel(String v) { res.setProfileLabel(v); return this; }
        public Builder disclaimer(String v) { res.setDisclaimer(v); return this; }
        public Builder holdingsCount(int v) { res.setHoldingsCount(v); return this; }
        public Builder totalInvestedValue(BigDecimal v) { res.setTotalInvestedValue(v); return this; }
        public Builder totalCurrentValue(BigDecimal v) { res.setTotalCurrentValue(v); return this; }
        public Builder totalGainLoss(BigDecimal v) { res.setTotalGainLoss(v); return this; }
        public Builder totalGainLossPercent(BigDecimal v) { res.setTotalGainLossPercent(v); return this; }
        public Builder largestHoldingSymbol(String v) { res.setLargestHoldingSymbol(v); return this; }
        public Builder largestHoldingWeightPercent(BigDecimal v) { res.setLargestHoldingWeightPercent(v); return this; }
        public Builder allocations(List<HoldingAllocationDto> v) { res.setAllocations(v); return this; }
        public Builder observations(List<String> v) { res.setObservations(v); return this; }
        public PortfolioHealthResponse build() { return res; }
    }
}
