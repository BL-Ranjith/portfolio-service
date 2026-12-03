package com.portfolio.repository;

import com.portfolio.entity.PortfolioHolding;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaDelete;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class PortfolioHoldingRepositoryImpl implements PortfolioHoldingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public PortfolioHolding save(PortfolioHolding holding) {
        if (holding.getId() == null) {
            entityManager.persist(holding);
            return holding;
        }
        return entityManager.merge(holding);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PortfolioHolding> findByUserIdOrderByCreatedAtDesc(String userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PortfolioHolding> cq = cb.createQuery(PortfolioHolding.class);
        Root<PortfolioHolding> root = cq.from(PortfolioHolding.class);
        cq.where(cb.equal(root.get("userId"), userId))
                .orderBy(cb.desc(root.get("createdAt")));
        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PortfolioHolding> findByIdAndUserId(Long id, String userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PortfolioHolding> cq = cb.createQuery(PortfolioHolding.class);
        Root<PortfolioHolding> root = cq.from(PortfolioHolding.class);
        cq.where(cb.and(
                cb.equal(root.get("id"), id),
                cb.equal(root.get("userId"), userId)
        ));
        return entityManager.createQuery(cq).getResultStream().findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PortfolioHolding> findByUserIdAndStockId(String userId, Long stockId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PortfolioHolding> cq = cb.createQuery(PortfolioHolding.class);
        Root<PortfolioHolding> root = cq.from(PortfolioHolding.class);
        cq.where(cb.and(
                cb.equal(root.get("userId"), userId),
                cb.equal(root.get("stock").get("id"), stockId)
        ));
        return entityManager.createQuery(cq).getResultStream().findFirst();
    }

    @Override
    public void delete(PortfolioHolding holding) {
        PortfolioHolding managed = entityManager.contains(holding)
                ? holding
                : entityManager.merge(holding);
        entityManager.remove(managed);
    }

    @Override
    public void deleteByUserId(String userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaDelete<PortfolioHolding> cd = cb.createCriteriaDelete(PortfolioHolding.class);
        Root<PortfolioHolding> root = cd.from(PortfolioHolding.class);
        cd.where(cb.equal(root.get("userId"), userId));
        entityManager.createQuery(cd).executeUpdate();
    }
}
