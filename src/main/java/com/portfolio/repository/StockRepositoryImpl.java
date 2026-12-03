package com.portfolio.repository;

import com.portfolio.entity.Stock;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class StockRepositoryImpl implements StockRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Stock save(Stock stock) {
        if (stock.getId() == null) {
            entityManager.persist(stock);
            return stock;
        }
        return entityManager.merge(stock);
    }

    @Override
    public List<Stock> saveAll(List<Stock> stocks) {
        List<Stock> saved = new ArrayList<>();
        for (Stock stock : stocks) {
            saved.add(save(stock));
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Stock> root = cq.from(Stock.class);
        cq.select(cb.count(root));
        return entityManager.createQuery(cq).getSingleResult();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stock> findAll() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Stock> cq = cb.createQuery(Stock.class);
        Root<Stock> root = cq.from(Stock.class);
        cq.select(root).orderBy(cb.asc(root.get("companyName")));
        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Stock> findByTickerSymbolIgnoreCase(String tickerSymbol) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Stock> cq = cb.createQuery(Stock.class);
        Root<Stock> root = cq.from(Stock.class);
        cq.where(cb.equal(cb.lower(root.get("tickerSymbol")), tickerSymbol.toLowerCase()));
        return entityManager.createQuery(cq).getResultStream().findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Stock> findByCompanyNameIgnoreCase(String companyName) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Stock> cq = cb.createQuery(Stock.class);
        Root<Stock> root = cq.from(Stock.class);
        cq.where(cb.equal(cb.lower(root.get("companyName")), companyName.toLowerCase()));
        return entityManager.createQuery(cq).getResultStream().findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stock> searchByQuery(String query) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Stock> cq = cb.createQuery(Stock.class);
        Root<Stock> root = cq.from(Stock.class);
        cq.select(root).distinct(true);

        if (query != null && !query.isBlank()) {
            String pattern = "%" + query.toLowerCase() + "%";
            Predicate tickerMatch = cb.like(cb.lower(root.get("tickerSymbol")), pattern);
            Predicate nameMatch = cb.like(cb.lower(root.get("companyName")), pattern);
            cq.where(cb.or(tickerMatch, nameMatch));
        }
        cq.orderBy(cb.asc(root.get("companyName")));
        return entityManager.createQuery(cq).getResultList();
    }
}
