package com.portfolio.controller;

import com.portfolio.client.UserServiceClient;
import com.portfolio.dto.*;
import com.portfolio.service.ExcelUploadService;
import com.portfolio.service.ExcelUploadService.ConflictMode;
import com.portfolio.service.PortfolioService;
import com.portfolio.service.PortfolioStreamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/portfolio")
@Tag(name = "Portfolio", description = "Manage user stock holdings, Excel uploads, and live portfolio SSE streams")
@SecurityRequirement(name = "bearerAuth")
public class PortfolioController {

    private static final Logger log = LoggerFactory.getLogger(PortfolioController.class);

    private final PortfolioService portfolioService;
    private final ExcelUploadService excelUploadService;
    private final UserServiceClient userServiceClient;
    private final PortfolioStreamService portfolioStreamService;

    public PortfolioController(PortfolioService portfolioService,
            ExcelUploadService excelUploadService,
            UserServiceClient userServiceClient,
            PortfolioStreamService portfolioStreamService) {
        this.portfolioService = portfolioService;
        this.excelUploadService = excelUploadService;
        this.userServiceClient = userServiceClient;
        this.portfolioStreamService = portfolioStreamService;
    }

    @Operation(summary = "Get user portfolio", description = "Returns all holdings and valuation summary for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Portfolio summary returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping({"", "/holdings"})
    public ResponseEntity<PortfolioSummaryResponse> getPortfolio(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioService.getUserPortfolio(resolvedUser));
    }

    @Operation(summary = "Stream portfolio updates", description = "Server-Sent Events (SSE) stream of live portfolio valuation updates")
    @ApiResponse(responseCode = "200", description = "SSE stream opened")
    @GetMapping(value = "/holdings/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamPortfolio(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestParam(value = "token", required = false) String tokenParam,
            @RequestParam(value = "userId", required = false) String userIdParam) {
        String effectiveAuth = null;
        if (authorization != null && !authorization.isBlank()) {
            effectiveAuth = authorization;
        } else if (tokenParam != null && !tokenParam.isBlank()) {
            String trimmed = tokenParam.trim();
            effectiveAuth = trimmed.startsWith("Bearer ") ? trimmed : "Bearer " + trimmed;
        }
        String effectiveUserId = (userIdHeader != null && !userIdHeader.isBlank()) ? userIdHeader : userIdParam;
        String resolvedUser = userServiceClient.resolveUserId(effectiveAuth, effectiveUserId);
        log.info("SSE portfolio stream subscribed for user '{}'", resolvedUser);
        return portfolioStreamService.subscribe(resolvedUser);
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
