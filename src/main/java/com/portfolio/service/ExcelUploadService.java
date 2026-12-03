package com.portfolio.service;

import com.portfolio.dto.ExcelUploadResponse;
import com.portfolio.dto.ExcelUploadResponse.ConflictItem;
import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import com.portfolio.exception.InvalidStockException;
import com.portfolio.repository.PortfolioHoldingRepository;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ExcelUploadService {

    private static final Logger log = LoggerFactory.getLogger(ExcelUploadService.class);

    public enum ConflictMode {
        ASK, OVERWRITE, ADD, SKIP
    }

    private final StockService stockService;
    private final PortfolioHoldingRepository holdingRepository;

    public ExcelUploadService(StockService stockService, PortfolioHoldingRepository holdingRepository) {
        this.stockService = stockService;
        this.holdingRepository = holdingRepository;
    }

    @Transactional
    public ExcelUploadResponse uploadPortfolioExcel(String userId, MultipartFile file, ConflictMode conflictMode) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }

        List<ParsedRow> validRows = new ArrayList<>();
        List<String> invalidEntries = new ArrayList<>();

        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if (filename.endsWith(".csv")) {
            parseCsv(file, validRows, invalidEntries);
        } else {
            parseExcel(file, validRows, invalidEntries);
        }

        List<ConflictItem> conflicts = new ArrayList<>();
        for (ParsedRow parsed : validRows) {
            Optional<PortfolioHolding> existing = holdingRepository.findByUserIdAndStockId(userId, parsed.stock().getId());
            existing.ifPresent(h -> conflicts.add(ConflictItem.builder()
                    .tickerSymbol(parsed.stock().getTickerSymbol())
                    .companyName(parsed.stock().getCompanyName())
                    .existingQuantity(h.getQuantity())
                    .existingBuyPrice(h.getBuyPrice())
                    .newQuantity(parsed.quantity())
                    .newBuyPrice(parsed.buyPrice())
                    .build()));
        }

        if (conflictMode == ConflictMode.ASK && !conflicts.isEmpty()) {
            log.info("User '{}' upload detected {} conflicts; awaiting user consent", userId, conflicts.size());
            return ExcelUploadResponse.builder()
                    .addedCount(0)
                    .updatedCount(0)
                    .skippedCount(0)
                    .requiresConsent(true)
                    .conflicts(conflicts)
                    .invalidEntries(invalidEntries)
                    .message("Conflicts detected for existing holdings. Please confirm how to resolve them.")
                    .build();
        }

        int added = 0;
        int updated = 0;
        int skipped = 0;

        for (ParsedRow parsed : validRows) {
            Optional<PortfolioHolding> existingOpt = holdingRepository.findByUserIdAndStockId(userId, parsed.stock().getId());
            if (existingOpt.isPresent()) {
                if (conflictMode == ConflictMode.SKIP) {
                    skipped++;
                    continue;
                }
                PortfolioHolding existing = existingOpt.get();
                if (conflictMode == ConflictMode.OVERWRITE) {
                    existing.setQuantity(parsed.quantity());
                    existing.setBuyPrice(parsed.buyPrice());
                } else {
                    int totalQty = existing.getQuantity() + parsed.quantity();
                    BigDecimal oldCost = existing.getBuyPrice().multiply(BigDecimal.valueOf(existing.getQuantity()));
                    BigDecimal newCost = parsed.buyPrice().multiply(BigDecimal.valueOf(parsed.quantity()));
                    BigDecimal avgPrice = oldCost.add(newCost).divide(BigDecimal.valueOf(totalQty), 2, RoundingMode.HALF_UP);
                    existing.setQuantity(totalQty);
                    existing.setBuyPrice(avgPrice);
                }
                holdingRepository.save(existing);
                updated++;
            } else {
                PortfolioHolding holding = PortfolioHolding.builder()
                        .userId(userId)
                        .stock(parsed.stock())
                        .quantity(parsed.quantity())
                        .buyPrice(parsed.buyPrice())
                        .build();
                holdingRepository.save(holding);
                added++;
            }
        }

        log.info("User '{}' uploaded portfolio file: added={}, updated={}, skipped={}, invalid={}",
                userId, added, updated, skipped, invalidEntries.size());

        return ExcelUploadResponse.builder()
                .addedCount(added)
                .updatedCount(updated)
                .skippedCount(skipped)
                .requiresConsent(false)
                .conflicts(List.of())
                .invalidEntries(invalidEntries)
                .message("Portfolio upload processed successfully.")
                .build();
    }

    private void parseExcel(MultipartFile file, List<ParsedRow> validRows, List<String> invalidEntries) {
        try (InputStream is = file.getInputStream(); Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            ColumnMapping cols = new ColumnMapping(0, 1, 2);

            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }
                if (i == 0 && isHeaderRow(row)) {
                    cols = detectColumns(row);
                    continue;
                }

                String stockIdentifier = getCellAsString(row.getCell(cols.stockCol));
                Integer quantity = getCellAsInteger(row.getCell(cols.qtyCol));
                BigDecimal buyPrice = getCellAsBigDecimal(row.getCell(cols.priceCol));

                addParsedRow(i + 1, stockIdentifier, quantity, buyPrice, validRows, invalidEntries);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse Excel file: " + e.getMessage(), e);
        }
    }

    private void parseCsv(MultipartFile file, List<ParsedRow> validRows, List<String> invalidEntries) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            ColumnMapping cols = new ColumnMapping(0, 1, 2);
            String line;
            int rowNum = 0;
            while ((line = reader.readLine()) != null) {
                rowNum++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (rowNum == 1 && isHeaderParts(parts)) {
                    cols = detectColumnsFromParts(parts);
                    continue;
                }
                String stockIdentifier = cols.stockCol < parts.length ? parts[cols.stockCol].trim() : null;
                Integer quantity = parseInteger(cols.qtyCol < parts.length ? parts[cols.qtyCol].trim() : null);
                BigDecimal buyPrice = parseBigDecimal(cols.priceCol < parts.length ? parts[cols.priceCol].trim() : null);

                addParsedRow(rowNum, stockIdentifier, quantity, buyPrice, validRows, invalidEntries);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse CSV file: " + e.getMessage(), e);
        }
    }

    private void addParsedRow(int rowNum, String stockIdentifier, Integer quantity, BigDecimal buyPrice,
                              List<ParsedRow> validRows, List<String> invalidEntries) {
        if (stockIdentifier == null || stockIdentifier.isBlank() || quantity == null || quantity <= 0
                || buyPrice == null || buyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            invalidEntries.add("Row " + rowNum + ": invalid data (stock='" + stockIdentifier + "', qty=" + quantity + ", price=" + buyPrice + ")");
            return;
        }
        try {
            Stock stock = stockService.resolveValidStock(stockIdentifier);
            validRows.add(new ParsedRow(stock, quantity, buyPrice.setScale(2, RoundingMode.HALF_UP)));
        } catch (InvalidStockException e) {
            invalidEntries.add("Row " + rowNum + ": " + e.getMessage());
        }
    }

    private boolean isHeaderRow(Row row) {
        String[] parts = new String[Math.max(3, row.getLastCellNum())];
        for (int c = 0; c < parts.length; c++) {
            parts[c] = getCellAsString(row.getCell(c));
        }
        return isHeaderParts(parts);
    }

    private boolean isHeaderParts(String[] parts) {
        for (String part : parts) {
            if (part == null) continue;
            String lower = part.toLowerCase();
            if (lower.contains("stock") || lower.contains("ticker") || lower.contains("symbol")
                    || lower.contains("company") || lower.contains("qty") || lower.contains("quantity")) {
                return true;
            }
        }
        return false;
    }

    private ColumnMapping detectColumns(Row row) {
        String[] parts = new String[Math.max(3, row.getLastCellNum())];
        for (int c = 0; c < parts.length; c++) {
            parts[c] = getCellAsString(row.getCell(c));
        }
        return detectColumnsFromParts(parts);
    }

    private ColumnMapping detectColumnsFromParts(String[] parts) {
        int stockCol = -1;
        int companyCol = -1;
        int qtyCol = 1;
        int priceCol = 2;

        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == null) continue;
            String h = parts[i].trim().toLowerCase();
            if (h.contains("ticker") || h.contains("symbol") || h.equals("stock")) {
                stockCol = i;
            } else if (h.contains("company") || h.equals("name")) {
                companyCol = i;
            } else if (h.contains("qty") || h.contains("quantity")) {
                qtyCol = i;
            } else if (h.contains("buy") || h.equals("price")) {
                priceCol = i;
            }
        }
        int resolvedStockCol = stockCol >= 0 ? stockCol : (companyCol >= 0 ? companyCol : 0);
        return new ColumnMapping(resolvedStockCol, qtyCol, priceCol);
    }

    private boolean isRowEmpty(Row row) {
        int maxCol = Math.max(3, row.getLastCellNum());
        for (int c = 0; c < maxCol; c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String val = getCellAsString(cell);
                if (val != null && !val.isBlank()) {
                    return false;
                }
            }
        }
        return true;
    }

    private String getCellAsString(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> null;
        };
    }

    private Integer getCellAsInteger(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            return parseInteger(cell.getStringCellValue().trim());
        }
        return null;
    }

    private BigDecimal getCellAsBigDecimal(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        } else if (cell.getCellType() == CellType.STRING) {
            return parseBigDecimal(cell.getStringCellValue().trim());
        }
        return null;
    }

    private Integer parseInteger(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return new BigDecimal(val);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private record ColumnMapping(int stockCol, int qtyCol, int priceCol) {}

    private record ParsedRow(Stock stock, Integer quantity, BigDecimal buyPrice) {}
}
