package ru.shortener;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class DefaultShortcutLink implements ShortcutLink {

    private static final String PREFIX = Config.getPrefix();
    private static final long LIFETIME_HOURS = Config.getLifetimeHours();

    private final Map<String, ShortLink> links =
            new ConcurrentHashMap<>();

    private final GenerateShortcutLink generator =
            new GenerateShortcutLink();

    @Override
    public synchronized CreateResult create(
            String originalLink, UUID userId, long limit) {

        URI uri = URI.create(originalLink);

        if (uri.getHost() == null ||
                !("http".equalsIgnoreCase(uri.getScheme()) ||
                        "https".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException("Некорректный URL");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Лимит должен быть больше нуля");
        }

        if (userId == null) {
            userId = UUID.randomUUID();
        }

        String code;

        do {
            code = generator.generate();
        } while (links.containsKey(code));

        ShortLink link = new ShortLink(
                originalLink,
                code,
                userId,
                new AtomicLong(limit),
                LocalDateTime.now().plusHours(LIFETIME_HOURS)
        );

        links.put(code, link);

        return new CreateResult(userId, PREFIX + code);
    }

    @Override
    public synchronized ResolveResult resolve(String shortcut) {

        String code = extractCode(shortcut);
        ShortLink link = links.get(code);

        if (link == null) {
            return new ResolveResult(null, "Ссылка не найдена");
        }

        if (!LocalDateTime.now().isBefore(link.expiresAt())) {
            links.remove(code);
            notifyOwner(link, "Срок действия ссылки истёк");
            return new ResolveResult(null, "Срок действия истёк");
        }

        if (link.remainingClicks().get() <= 0) {
            return new ResolveResult(null, "Лимит исчерпан");
        }

        long remaining = link.remainingClicks().decrementAndGet();

        if (remaining == 0) {
            links.remove(code);
            notifyOwner(link, "Лимит переходов исчерпан");
        }

        return new ResolveResult(link.originalUrl(), null);
    }

    @Override
    public synchronized List<ShortLink> getUserLinks(UUID userId) {
        removeExpired();

        return links.values().stream()
                .filter(link -> link.userId().equals(userId))
                .toList();
    }

    @Override
    public synchronized boolean updateLimit(
            String shortcut, UUID userId, long limit) {

        removeExpired();

        ShortLink link = links.get(extractCode(shortcut));

        if (link == null ||
                !link.userId().equals(userId) ||
                limit <= 0) {
            return false;
        }

        link.remainingClicks().set(limit);
        return true;
    }

    @Override
    public synchronized boolean delete(
            String shortcut, UUID userId) {

        String code = extractCode(shortcut);
        ShortLink link = links.get(code);

        if (link == null || !link.userId().equals(userId)) {
            return false;
        }

        links.remove(code);
        return true;
    }

    @Override
    public synchronized void removeExpired() {

        LocalDateTime now = LocalDateTime.now();

        links.values().removeIf(link -> {
            if (!now.isBefore(link.expiresAt())) {
                notifyOwner(link, "Срок действия ссылки истёк");
                return true;
            }
            return false;
        });
    }

    private String extractCode(String shortcut) {
        return shortcut.trim()
                .replaceFirst("^https?://", "")
                .replaceFirst("^short\\.local/", "");
    }

    private void notifyOwner(ShortLink link, String message) {
        System.out.println(
                "\nУведомление для пользователя " + link.userId()
                        + ": " + message
                        + ". Создайте новую ссылку."
        );
    }
}