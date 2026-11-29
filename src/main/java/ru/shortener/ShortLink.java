package ru.shortener;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public record ShortLink(
        String originalUrl,
        String shortCode,
        UUID userId,
        AtomicLong remainingClicks,
        LocalDateTime expiresAt
) {
}