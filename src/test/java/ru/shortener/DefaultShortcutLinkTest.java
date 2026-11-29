package ru.shortener;

import org.junit.jupiter.api.Test;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class DefaultShortcutLinkTest {

    @Test
    void testCreateLink() {
        var service = new DefaultShortcutLink();

        var result = service.create(
                "https://www.google.com", null, 10);

        assertNotNull(result.userId());
        assertNotNull(result.shortcut());
    }

    @Test
    void testUniqueLinks() {
        var service = new DefaultShortcutLink();

        var first = service.create(
                "https://www.google.com", UUID.randomUUID(), 10);

        var second = service.create(
                "https://www.google.com", UUID.randomUUID(), 10);

        assertNotEquals(first.shortcut(), second.shortcut());
    }

    @Test
    void testClickLimit() {
        var service = new DefaultShortcutLink();

        var result = service.create(
                "https://www.google.com", null, 2);

        assertNotNull(service.resolve(result.shortcut()).originalLink());
        assertNotNull(service.resolve(result.shortcut()).originalLink());
        assertNotNull(service.resolve(result.shortcut()).error());
    }

    @Test
    void testOwnerAccess() {
        var service = new DefaultShortcutLink();

        var result = service.create(
                "https://www.google.com", null, 10);

        UUID anotherUser = UUID.randomUUID();

        assertFalse(service.updateLimit(
                result.shortcut(), anotherUser, 50));

        assertFalse(service.delete(
                result.shortcut(), anotherUser));
    }

    @Test
    void testDeleteLink() {
        var service = new DefaultShortcutLink();

        var result = service.create(
                "https://www.google.com", null, 10);

        assertTrue(service.delete(
                result.shortcut(), result.userId()));

        assertNotNull(service.resolve(result.shortcut()).error());
    }
}