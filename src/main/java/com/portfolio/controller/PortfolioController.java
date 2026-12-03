package com.portfolio.controller;

import com.portfolio.client.UserServiceClient;
import com.portfolio.dto.*;
import com.portfolio.service.ExcelUploadService;
import com.portfolio.service.ExcelUploadService.ConflictMode;
import com.portfolio.service.PortfolioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private static final Logger log = LoggerFactory.getLogger(PortfolioController.class);

    private final PortfolioService portfolioService;
    private final ExcelUploadService excelUploadService;
    private final UserServiceClient userServiceClient;

    public PortfolioController(PortfolioService portfolioService,
            ExcelUploadService excelUploadService,
            UserServiceClient userServiceClient) {
        this.portfolioService = portfolioService;
        this.excelUploadService = excelUploadService;
        this.userServiceClient = userServiceClient;
    }

    @GetMapping({"", "/holdings"})
    public ResponseEntity<PortfolioSummaryResponse> getPortfolio(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioService.getUserPortfolio(resolvedUser));
    }

    @PostMapping({"", "/holdings"})
    public ResponseEntity<HoldingResponse> addHolding(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody HoldingRequest request) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        log.info("Adding holding for user '{}': ticker={}, qty={}, buyPrice={}",
                resolvedUser, request.getTicker(), request.getQuantity(), request.getBuyPrice());
        HoldingResponse response = portfolioService.addHolding(resolvedUser, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping({"/{id}", "/holdings/{id}"})
    public ResponseEntity<HoldingResponse> updateHolding(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateHoldingRequest request) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioService.updateHolding(resolvedUser, id, request));
    }

    @DeleteMapping({"/{id}", "/holdings/{id}"})
    public ResponseEntity<Void> deleteHolding(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        portfolioService.deleteHolding(resolvedUser, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping({"", "/holdings"})
    public ResponseEntity<Void> deleteAllHoldings(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        portfolioService.deleteAllHoldings(resolvedUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ExcelUploadResponse> uploadPortfolio(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "conflictMode", defaultValue = "ASK") ConflictMode conflictMode) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(excelUploadService.uploadPortfolioExcel(resolvedUser, file, conflictMode));
    }
}
