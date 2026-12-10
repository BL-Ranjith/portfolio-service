package com.portfolio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.client.UserServiceClient;
import com.portfolio.dto.*;
import com.portfolio.exception.UnauthorizedException;
import com.portfolio.service.ExcelUploadService;
import com.portfolio.service.PortfolioService;
import com.portfolio.service.PortfolioStreamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PortfolioController.class)
class PortfolioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PortfolioService portfolioService;

    @MockBean
    private ExcelUploadService excelUploadService;

    @MockBean
    private UserServiceClient userServiceClient;

    @MockBean
    private PortfolioStreamService portfolioStreamService;

    @Test
    void getPortfolio_withUserIdHeader_returnsSummary() throws Exception {
        PortfolioSummaryResponse summary = PortfolioSummaryResponse.builder()
                .holdings(List.of())
                .totalInvestment(BigDecimal.ZERO)
                .marketValue(BigDecimal.ZERO)
                .gainLoss(BigDecimal.ZERO)
                .gainPct(BigDecimal.ZERO)
                .build();
        when(userServiceClient.resolveUserId(null, "investor@test.com")).thenReturn("investor@test.com");
        when(portfolioService.getUserPortfolio("investor@test.com")).thenReturn(summary);

        mockMvc.perform(get("/api/portfolio/holdings")
                        .header("X-User-Id", "investor@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvestment").value(0));
    }

    @Test
    void getPortfolio_withBearerToken_resolvesViaUserService() throws Exception {
        PortfolioSummaryResponse summary = PortfolioSummaryResponse.builder()
                .holdings(List.of())
                .totalInvestment(BigDecimal.ZERO)
                .marketValue(BigDecimal.ZERO)
                .gainLoss(BigDecimal.ZERO)
                .gainPct(BigDecimal.ZERO)
                .build();
        when(userServiceClient.resolveUserId("Bearer valid-jwt", null)).thenReturn("ranji@gmail.com");
        when(portfolioService.getUserPortfolio("ranji@gmail.com")).thenReturn(summary);

        mockMvc.perform(get("/api/portfolio/holdings")
                        .header("Authorization", "Bearer valid-jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvestment").value(0));
    }

    @Test
    void getPortfolio_invalidBearerToken_returnsUnauthorized() throws Exception {
        when(userServiceClient.resolveUserId("Bearer bad-jwt", null))
                .thenThrow(new UnauthorizedException("Invalid or expired token"));

        mockMvc.perform(get("/api/portfolio/holdings")
                        .header("Authorization", "Bearer bad-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid or expired token"));
    }

    @Test
    void addHolding_returnsCreated() throws Exception {
        HoldingRequest request = new HoldingRequest("RELIANCE", 10, new BigDecimal("2500.00"));
        HoldingResponse response = HoldingResponse.builder()
                .id(1L)
                .ticker("RELIANCE")
                .quantity(10)
                .buyPrice(new BigDecimal("2500.00"))
                .build();
        when(userServiceClient.resolveUserId(null, "investor@test.com")).thenReturn("investor@test.com");
        when(portfolioService.addHolding(eq("investor@test.com"), any(HoldingRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/portfolio/holdings")
                        .header("X-User-Id", "investor@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticker").value("RELIANCE"));
    }

    @Test
    void deleteHolding_returnsNoContent() throws Exception {
        when(userServiceClient.resolveUserId(null, "investor@test.com")).thenReturn("investor@test.com");

        mockMvc.perform(delete("/api/portfolio/holdings/1")
                        .header("X-User-Id", "investor@test.com"))
                .andExpect(status().isNoContent());
    }
}
