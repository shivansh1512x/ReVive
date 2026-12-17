
package com.revive.service;

import com.revive.exception.AiRateLimitException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class AiRateLimitService {

    private static final Duration COOLDOWN = Duration.ofSeconds(10);

    private final JdbcTemplate jdbcTemplate;

    public AiRateLimitService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void checkLimit(Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getName() == null ||
                authentication.getName().isBlank()) {

            throw new IllegalStateException(
                    "Authentication is required."
            );
        }

        String userEmail = authentication.getName();

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // Create a row if this user is making their first AI request.
        jdbcTemplate.update("""
                INSERT IGNORE INTO ai_request_limits
                (user_email, last_request_at)
                VALUES (?, ?)
                """, userEmail, LocalDateTime.of(1970, 1, 1, 0, 0));

        // Lock this user's row to prevent concurrent requests
        // from bypassing the cooldown.
        LocalDateTime lastRequest = jdbcTemplate.queryForObject(
                """
                SELECT last_request_at
                FROM ai_request_limits
                WHERE user_email = ?
                FOR UPDATE
                """,
                LocalDateTime.class,
                userEmail
        );

        if (lastRequest == null) {
            throw new IllegalStateException(
                    "Unable to verify AI request limit."
            );
        }

        Duration elapsed = Duration.between(lastRequest, now);

        if (elapsed.compareTo(COOLDOWN) < 0) {
            throw new AiRateLimitException(
                    "Please wait before making another AI request."
            );
        }

        jdbcTemplate.update(
                """
                UPDATE ai_request_limits
                SET last_request_at = ?
                WHERE user_email = ?
                """,
                now,
                userEmail
        );
    }
}
