package com.portfolio.repository;

import com.portfolio.entity.PortfolioHolding;

import java.util.List;
import java.util.Optional;

public interface PortfolioHoldingRepository {

    PortfolioHolding save(PortfolioHolding holding);

    List<PortfolioHolding> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<PortfolioHolding> findByIdAndUserId(Long id, String userId);

    Optional<PortfolioHolding> findByUserIdAndStockId(String userId, Long stockId);

    void delete(PortfolioHolding holding);

    void deleteByUserId(String userId);
}
