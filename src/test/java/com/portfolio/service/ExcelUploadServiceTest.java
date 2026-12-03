package com.portfolio.service;

import com.portfolio.dto.ExcelUploadResponse;
import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import com.portfolio.exception.InvalidStockException;
import com.portfolio.repository.PortfolioHoldingRepository;
import com.portfolio.service.ExcelUploadService.ConflictMode;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExcelUploadServiceTest {

    @Mock
    private StockService stockService;

    @Mock
    private PortfolioHoldingRepository holdingRepository;

    @InjectMocks
    private ExcelUploadService excelUploadService;

    private Stock reliance;

    @BeforeEach
    void setUp() {
        reliance = Stock.builder().id(1L).tickerSymbol("RELIANCE").companyName("Reliance Industries Ltd").build();
    }

    private MockMultipartFile createExcelFile(Object[][] rows) throws Exception {
        try (Workbook wb = new HSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Portfolio");
            for (int i = 0; i < rows.length; i++) {
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue(rows[i][0].toString());
                if (rows[i][1] instanceof Number n) {
                    row.createCell(1).setCellValue(n.doubleValue());
                } else {
                    row.createCell(1).setCellValue(rows[i][1].toString());
                }
                if (rows[i][2] instanceof Number n) {
                    row.createCell(2).setCellValue(n.doubleValue());
                } else {
                    row.createCell(2).setCellValue(rows[i][2].toString());
                }
            }
            wb.write(out);
            return new MockMultipartFile("file", "portfolio.xls", "application/vnd.ms-excel", out.toByteArray());
        }
    }

    @Test
    void uploadPortfolioExcel_validAndInvalidRows_processesCorrectly() throws Exception {
        MockMultipartFile file = createExcelFile(new Object[][]{
                {"Stock", "Qty", "Buy Price"},
                {"RELIANCE", 10, 2400.50},
                {"INVALID_TICKER", 5, 100.00}
        });

        when(stockService.resolveValidStock("RELIANCE")).thenReturn(reliance);
        when(stockService.resolveValidStock("INVALID_TICKER")).thenThrow(new InvalidStockException("Invalid stock"));
        when(holdingRepository.findByUserIdAndStockId("user1", 1L)).thenReturn(Optional.empty());

        ExcelUploadResponse response = excelUploadService.uploadPortfolioExcel("user1", file, ConflictMode.ASK);

        assertThat(response.getAddedCount()).isEqualTo(1);
        assertThat(response.isRequiresConsent()).isFalse();
        assertThat(response.getInvalidEntries()).hasSize(1);
        verify(holdingRepository, times(1)).save(any(PortfolioHolding.class));
    }

    @Test
    void uploadPortfolioExcel_conflictWithAskMode_returnsRequiresConsent() throws Exception {
        MockMultipartFile file = createExcelFile(new Object[][]{
                {"RELIANCE", 10, 2500.00}
        });

        PortfolioHolding existing = PortfolioHolding.builder()
                .id(1L).userId("user1").stock(reliance).quantity(5).buyPrice(new BigDecimal("2000.00")).build();

        when(stockService.resolveValidStock("RELIANCE")).thenReturn(reliance);
        when(holdingRepository.findByUserIdAndStockId("user1", 1L)).thenReturn(Optional.of(existing));

        ExcelUploadResponse response = excelUploadService.uploadPortfolioExcel("user1", file, ConflictMode.ASK);

        assertThat(response.isRequiresConsent()).isTrue();
        assertThat(response.getConflicts()).hasSize(1);
        verify(holdingRepository, never()).save(any());
    }

    @Test
    void uploadPortfolioExcel_conflictWithOverwriteMode_updatesHolding() throws Exception {
        MockMultipartFile file = createExcelFile(new Object[][]{
                {"RELIANCE", 10, 2500.00}
        });

        PortfolioHolding existing = PortfolioHolding.builder()
                .id(1L).userId("user1").stock(reliance).quantity(5).buyPrice(new BigDecimal("2000.00")).build();

        when(stockService.resolveValidStock("RELIANCE")).thenReturn(reliance);
        when(holdingRepository.findByUserIdAndStockId("user1", 1L)).thenReturn(Optional.of(existing));

        ExcelUploadResponse response = excelUploadService.uploadPortfolioExcel("user1", file, ConflictMode.OVERWRITE);

        assertThat(response.isRequiresConsent()).isFalse();
        assertThat(response.getUpdatedCount()).isEqualTo(1);
        assertThat(existing.getQuantity()).isEqualTo(10);
        verify(holdingRepository).save(existing);
    }
}
