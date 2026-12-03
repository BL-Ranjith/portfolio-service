package com.portfolio.repository;

import com.portfolio.entity.PortfolioHolding;
import com.portfolio.entity.Stock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HibernateRepositoryTest {

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private PortfolioHoldingRepository holdingRepository;

    @Test
    void stockRepositoryImpl_seededAndQueriesWork() {
        assertThat(stockRepository.count()).isEqualTo(50);

        Optional<Stock> byTicker = stockRepository.findByTickerSymbolIgnoreCase("reliance");
        assertThat(byTicker).isPresent();
        assertThat(byTicker.get().getCompanyName()).isEqualTo("Reliance Industries Ltd");

        Optional<Stock> byName = stockRepository.findByCompanyNameIgnoreCase("Tata Consultancy Services Ltd");
        assertThat(byName).isPresent();

        List<Stock> search = stockRepository.searchByQuery("tata");
        assertThat(search).isNotEmpty();
    }

    @Test
    void portfolioHoldingRepositoryImpl_crudWorks() {
        Stock reliance = stockRepository.findByTickerSymbolIgnoreCase("RELIANCE").orElseThrow();

        PortfolioHolding holding = PortfolioHolding.builder()
                .userId("hib-user@test.com")
                .stock(reliance)
                .quantity(10)
                .buyPrice(new BigDecimal("2500.00"))
                .build();

        PortfolioHolding saved = holdingRepository.save(holding);
        assertThat(saved.getId()).isNotNull();

        List<PortfolioHolding> list = holdingRepository.findByUserIdOrderByCreatedAtDesc("hib-user@test.com");
        assertThat(list).hasSize(1);

        assertThat(holdingRepository.findByIdAndUserId(saved.getId(), "hib-user@test.com")).isPresent();
        assertThat(holdingRepository.findByUserIdAndStockId("hib-user@test.com", reliance.getId())).isPresent();

        saved.setQuantity(25);
        PortfolioHolding updated = holdingRepository.save(saved);
        assertThat(updated.getQuantity()).isEqualTo(25);

        holdingRepository.deleteByUserId("hib-user@test.com");
        assertThat(holdingRepository.findByUserIdOrderByCreatedAtDesc("hib-user@test.com")).isEmpty();
    }
}
