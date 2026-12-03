package com.portfolio.dto;

import java.math.BigDecimal;
import java.util.List;

public class ExcelUploadResponse {
    private int addedCount;
    private int updatedCount;
    private int skippedCount;
    private boolean requiresConsent;
    private List<ConflictItem> conflicts;
    private List<String> invalidEntries;
    private String message;

    public ExcelUploadResponse() {
    }

    public ExcelUploadResponse(int addedCount, int updatedCount, int skippedCount, boolean requiresConsent,
                               List<ConflictItem> conflicts, List<String> invalidEntries, String message) {
        this.addedCount = addedCount;
        this.updatedCount = updatedCount;
        this.skippedCount = skippedCount;
        this.requiresConsent = requiresConsent;
        this.conflicts = conflicts;
        this.invalidEntries = invalidEntries;
        this.message = message;
    }

    public int getAddedCount() {
        return addedCount;
    }

    public void setAddedCount(int addedCount) {
        this.addedCount = addedCount;
    }

    public int getUpdatedCount() {
        return updatedCount;
    }

    public void setUpdatedCount(int updatedCount) {
        this.updatedCount = updatedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public boolean isRequiresConsent() {
        return requiresConsent;
    }

    public void setRequiresConsent(boolean requiresConsent) {
        this.requiresConsent = requiresConsent;
    }

    public List<ConflictItem> getConflicts() {
        return conflicts;
    }

    public void setConflicts(List<ConflictItem> conflicts) {
        this.conflicts = conflicts;
    }

    public List<String> getInvalidEntries() {
        return invalidEntries;
    }

    public void setInvalidEntries(List<String> invalidEntries) {
        this.invalidEntries = invalidEntries;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int addedCount;
        private int updatedCount;
        private int skippedCount;
        private boolean requiresConsent;
        private List<ConflictItem> conflicts;
        private List<String> invalidEntries;
        private String message;

        public Builder addedCount(int addedCount) {
            this.addedCount = addedCount;
            return this;
        }

        public Builder updatedCount(int updatedCount) {
            this.updatedCount = updatedCount;
            return this;
        }

        public Builder skippedCount(int skippedCount) {
            this.skippedCount = skippedCount;
            return this;
        }

        public Builder requiresConsent(boolean requiresConsent) {
            this.requiresConsent = requiresConsent;
            return this;
        }

        public Builder conflicts(List<ConflictItem> conflicts) {
            this.conflicts = conflicts;
            return this;
        }

        public Builder invalidEntries(List<String> invalidEntries) {
            this.invalidEntries = invalidEntries;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public ExcelUploadResponse build() {
            return new ExcelUploadResponse(addedCount, updatedCount, skippedCount, requiresConsent, conflicts, invalidEntries, message);
        }
    }

    public static class ConflictItem {
        private String tickerSymbol;
        private String companyName;
        private Integer existingQuantity;
        private BigDecimal existingBuyPrice;
        private Integer newQuantity;
        private BigDecimal newBuyPrice;

        public ConflictItem() {
        }

        public ConflictItem(String tickerSymbol, String companyName, Integer existingQuantity,
                            BigDecimal existingBuyPrice, Integer newQuantity, BigDecimal newBuyPrice) {
            this.tickerSymbol = tickerSymbol;
            this.companyName = companyName;
            this.existingQuantity = existingQuantity;
            this.existingBuyPrice = existingBuyPrice;
            this.newQuantity = newQuantity;
            this.newBuyPrice = newBuyPrice;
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

        public Integer getExistingQuantity() {
            return existingQuantity;
        }

        public void setExistingQuantity(Integer existingQuantity) {
            this.existingQuantity = existingQuantity;
        }

        public BigDecimal getExistingBuyPrice() {
            return existingBuyPrice;
        }

        public void setExistingBuyPrice(BigDecimal existingBuyPrice) {
            this.existingBuyPrice = existingBuyPrice;
        }

        public Integer getNewQuantity() {
            return newQuantity;
        }

        public void setNewQuantity(Integer newQuantity) {
            this.newQuantity = newQuantity;
        }

        public BigDecimal getNewBuyPrice() {
            return newBuyPrice;
        }

        public void setNewBuyPrice(BigDecimal newBuyPrice) {
            this.newBuyPrice = newBuyPrice;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private String tickerSymbol;
            private String companyName;
            private Integer existingQuantity;
            private BigDecimal existingBuyPrice;
            private Integer newQuantity;
            private BigDecimal newBuyPrice;

            public Builder tickerSymbol(String tickerSymbol) {
                this.tickerSymbol = tickerSymbol;
                return this;
            }

            public Builder companyName(String companyName) {
                this.companyName = companyName;
                return this;
            }

            public Builder existingQuantity(Integer existingQuantity) {
                this.existingQuantity = existingQuantity;
                return this;
            }

            public Builder existingBuyPrice(BigDecimal existingBuyPrice) {
                this.existingBuyPrice = existingBuyPrice;
                return this;
            }

            public Builder newQuantity(Integer newQuantity) {
                this.newQuantity = newQuantity;
                return this;
            }

            public Builder newBuyPrice(BigDecimal newBuyPrice) {
                this.newBuyPrice = newBuyPrice;
                return this;
            }

            public ConflictItem build() {
                return new ConflictItem(tickerSymbol, companyName, existingQuantity, existingBuyPrice, newQuantity, newBuyPrice);
            }
        }
    }
}
