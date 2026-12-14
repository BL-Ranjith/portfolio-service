package com.portfolio.dto;

import java.math.BigDecimal;

public class WhatIfScenarioResponse {
    private String scope;
    private BigDecimal percentageChange;
    private BigDecimal currentValue;
    private BigDecimal estimatedValue;
    private BigDecimal estimatedImpact;
    private BigDecimal currentReturnPercent;
    private BigDecimal estimatedReturnPercent;
    private String disclaimer;

    public WhatIfScenarioResponse() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public BigDecimal getPercentageChange() { return percentageChange; }
    public void setPercentageChange(BigDecimal percentageChange) { this.percentageChange = percentageChange; }
    public BigDecimal getCurrentValue() { return currentValue; }
    public void setCurrentValue(BigDecimal currentValue) { this.currentValue = currentValue; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }
    public BigDecimal getEstimatedImpact() { return estimatedImpact; }
    public void setEstimatedImpact(BigDecimal estimatedImpact) { this.estimatedImpact = estimatedImpact; }
    public BigDecimal getCurrentReturnPercent() { return currentReturnPercent; }
    public void setCurrentReturnPercent(BigDecimal currentReturnPercent) { this.currentReturnPercent = currentReturnPercent; }
    public BigDecimal getEstimatedReturnPercent() { return estimatedReturnPercent; }
    public void setEstimatedReturnPercent(BigDecimal estimatedReturnPercent) { this.estimatedReturnPercent = estimatedReturnPercent; }
    public String getDisclaimer() { return disclaimer; }
    public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }

    public static class Builder {
        private final WhatIfScenarioResponse res = new WhatIfScenarioResponse();
        public Builder scope(String v) { res.setScope(v); return this; }
        public Builder percentageChange(BigDecimal v) { res.setPercentageChange(v); return this; }
        public Builder currentValue(BigDecimal v) { res.setCurrentValue(v); return this; }
        public Builder estimatedValue(BigDecimal v) { res.setEstimatedValue(v); return this; }
        public Builder estimatedImpact(BigDecimal v) { res.setEstimatedImpact(v); return this; }
        public Builder currentReturnPercent(BigDecimal v) { res.setCurrentReturnPercent(v); return this; }
        public Builder estimatedReturnPercent(BigDecimal v) { res.setEstimatedReturnPercent(v); return this; }
        public Builder disclaimer(String v) { res.setDisclaimer(v); return this; }
        public WhatIfScenarioResponse build() { return res; }
    }
}
