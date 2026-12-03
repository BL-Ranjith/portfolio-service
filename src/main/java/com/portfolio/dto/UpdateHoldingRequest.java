package com.portfolio.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class UpdateHoldingRequest {

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @JsonAlias({"qty", "shares"})
    private Integer quantity;

    @NotNull(message = "Buy price is required")
    @DecimalMin(value = "0.01", message = "Buy price must be greater than 0")
    @JsonAlias({"avgBuyPrice", "buyingPrice", "price"})
    private BigDecimal buyPrice;

    public UpdateHoldingRequest() {
    }

    public UpdateHoldingRequest(Integer quantity, BigDecimal buyPrice) {
        this.quantity = quantity;
        this.buyPrice = buyPrice;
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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer quantity;
        private BigDecimal buyPrice;

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder buyPrice(BigDecimal buyPrice) {
            this.buyPrice = buyPrice;
            return this;
        }

        public UpdateHoldingRequest build() {
            return new UpdateHoldingRequest(quantity, buyPrice);
        }
    }
}
