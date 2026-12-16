package com.portfolio.controller;

import com.portfolio.client.UserServiceClient;
import com.portfolio.dto.PortfolioHealthResponse;
import com.portfolio.dto.WhatIfScenarioRequest;
import com.portfolio.dto.WhatIfScenarioResponse;
import com.portfolio.service.PortfolioHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio/health")
@Tag(name = "Portfolio Health", description = "Portfolio health score, diversification analysis, and what-if scenario simulation")
@SecurityRequirement(name = "bearerAuth")
public class PortfolioHealthController {

    private final PortfolioHealthService portfolioHealthService;
    private final UserServiceClient userServiceClient;

    public PortfolioHealthController(PortfolioHealthService portfolioHealthService,
                                     UserServiceClient userServiceClient) {
        this.portfolioHealthService = portfolioHealthService;
        this.userServiceClient = userServiceClient;
    }

    @Operation(summary = "Analyze portfolio health", description = "Calculates portfolio health score, allocation weights, concentration metrics, and observations for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Portfolio health analysis returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping
    public ResponseEntity<PortfolioHealthResponse> getPortfolioHealth(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioHealthService.analyzePortfolioHealth(resolvedUser));
    }

    @Operation(summary = "Simulate what-if scenario", description = "Applies a hypothetical percentage price movement to a holding or the entire portfolio without modifying actual holdings")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "What-if simulation result returned"),
            @ApiResponse(responseCode = "400", description = "Invalid scenario request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/what-if")
    public ResponseEntity<WhatIfScenarioResponse> simulateWhatIf(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody WhatIfScenarioRequest request) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioHealthService.simulateWhatIf(resolvedUser, request));
    }
}
