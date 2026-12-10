package com.portfolio.service;

import com.portfolio.dto.PortfolioSummaryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class PortfolioStreamService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioStreamService.class);

    private final PortfolioService portfolioService;
    private final List<UserSubscription> subscriptions = new CopyOnWriteArrayList<>();

    public PortfolioStreamService(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    public SseEmitter subscribe(String userId) {
        SseEmitter emitter = new SseEmitter(0L);
        UserSubscription sub = new UserSubscription(userId, emitter);
        subscriptions.add(sub);

        emitter.onCompletion(() -> subscriptions.remove(sub));
        emitter.onTimeout(() -> subscriptions.remove(sub));
        emitter.onError(ex -> subscriptions.remove(sub));

        try {
            PortfolioSummaryResponse initial = portfolioService.getUserPortfolio(userId);
            emitter.send(SseEmitter.event().name("portfolio-update").data(initial));
        } catch (Exception e) {
            subscriptions.remove(sub);
        }
        return emitter;
    }

    @Scheduled(fixedRateString = "${app.kafka.poll-interval-ms:5000}")
    public void pushLivePortfolioUpdates() {
        if (subscriptions.isEmpty()) {
            return;
        }
        List<UserSubscription> dead = new ArrayList<>();
        for (UserSubscription sub : subscriptions) {
            try {
                PortfolioSummaryResponse summary = portfolioService.getUserPortfolio(sub.userId());
                sub.emitter().send(SseEmitter.event().name("portfolio-update").data(summary));
            } catch (Exception e) {
                dead.add(sub);
            }
        }
        if (!dead.isEmpty()) {
            subscriptions.removeAll(dead);
            log.debug("Removed {} closed portfolio SSE subscriptions", dead.size());
        }
    }

    private record UserSubscription(String userId, SseEmitter emitter) {}
}
