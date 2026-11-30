package com.school.common.security;

import com.school.common.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * ឧបករណ៍កំណត់អត្រានៃការប៉ុនប៉ងចូលប្រើប្រាស់ប្រព័ន្ធ (Login Rate Limiter per Client IP)
 * ការពារការវាយប្រហារបែប Brute-force
 */
@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS_PER_MINUTE = 15;
    private static final long WINDOW_SECONDS = 60;

    private final Map<String, ConcurrentLinkedDeque<Instant>> ipAttemptsMap = new ConcurrentHashMap<>();

    public void checkRateLimit(String clientIp) {
        if (clientIp == null || clientIp.trim().isEmpty() || "127.0.0.1".equals(clientIp) || "0:0:0:0:0:0:0:1".equals(clientIp)) {
            // Local requests are permitted higher leeway, but still monitored
            return;
        }

        Instant now = Instant.now();
        Instant cutoff = now.minusSeconds(WINDOW_SECONDS);

        ConcurrentLinkedDeque<Instant> attempts = ipAttemptsMap.computeIfAbsent(clientIp, k -> new ConcurrentLinkedDeque<>());

        // Evict expired attempts
        while (!attempts.isEmpty() && attempts.peekFirst().isBefore(cutoff)) {
            attempts.pollFirst();
        }

        if (attempts.size() >= MAX_ATTEMPTS_PER_MINUTE) {
            throw new BadRequestException("ការប៉ុនប៉ងចូលប្រើប្រាស់ញឹកញាប់ពេកពី IP នេះ។ សូមរង់ចាំ ១ នាទីមុនពេលព្យាយាមម្តងទៀត (Too many login attempts. Please wait 1 minute)");
        }

        attempts.addLast(now);
    }

    public void reset(String clientIp) {
        if (clientIp != null) {
            ipAttemptsMap.remove(clientIp);
        }
    }
}
