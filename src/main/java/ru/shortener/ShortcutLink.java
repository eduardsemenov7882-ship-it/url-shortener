package ru.shortener;

import java.util.List;
import java.util.UUID;

public interface ShortcutLink {

    record CreateResult(UUID userId, String shortcut) {
    }

    record ResolveResult(String originalLink, String error) {
    }

    CreateResult create(String originalLink, UUID userId, long limit);

    ResolveResult resolve(String shortcut);

    List<ShortLink> getUserLinks(UUID userId);

    boolean updateLimit(String shortcut, UUID userId, long limit);

    boolean delete(String shortcut, UUID userId);

    void removeExpired();
}