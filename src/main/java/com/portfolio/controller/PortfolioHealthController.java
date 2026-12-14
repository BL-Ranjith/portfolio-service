package com.portfolio.controller;

import com.portfolio.client.UserServiceClient;
import com.portfolio.dto.PortfolioHealthResponse;
import com.portfolio.dto.WhatIfScenarioRequest;
import com.portfolio.dto.WhatIfScenarioResponse;
import com.portfolio.service.PortfolioHealthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio/health")
public class PortfolioHealthController {

    private final PortfolioHealthService portfolioHealthService;
    private final UserServiceClient userServiceClient;

    public PortfolioHealthController(PortfolioHealthService portfolioHealthService,
                                     UserServiceClient userServiceClient) {
        this.portfolioHealthService = portfolioHealthService;
        this.userServiceClient = userServiceClient;
    }

    @GetMapping
    public ResponseEntity<PortfolioHealthResponse> getPortfolioHealth(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioHealthService.analyzePortfolioHealth(resolvedUser));
    }

    @PostMapping("/what-if")
    public ResponseEntity<WhatIfScenarioResponse> simulateWhatIf(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody WhatIfScenarioRequest request) {
        String resolvedUser = userServiceClient.resolveUserId(authorization, userId);
        return ResponseEntity.ok(portfolioHealthService.simulateWhatIf(resolvedUser, request));
    }
}
