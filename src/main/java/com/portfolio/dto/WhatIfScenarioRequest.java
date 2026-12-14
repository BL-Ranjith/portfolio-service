package com.portfolio.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class WhatIfScenarioRequest {

    /** "ALL" (or "ENTIRE_PORTFOLIO") for entire portfolio, or a specific ticker symbol. */
    private String scope;

    @NotNull(message = "Percentage change is required")
    @DecimalMin(value = "-100.0", message = "Percentage change cannot be less than -100%")
    @DecimalMax(value = "1000.0", message = "Percentage change cannot exceed 1000%")
    private BigDecimal percentageChange;

    public WhatIfScenarioRequest() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public BigDecimal getPercentageChange() { return percentageChange; }
    public void setPercentageChange(BigDecimal percentageChange) { this.percentageChange = percentageChange; }

    public static class Builder {
        private final WhatIfScenarioRequest req = new WhatIfScenarioRequest();
        public Builder scope(String v) { req.setScope(v); return this; }
        public Builder percentageChange(BigDecimal v) { req.setPercentageChange(v); return this; }
        public WhatIfScenarioRequest build() { return req; }
    }
}
