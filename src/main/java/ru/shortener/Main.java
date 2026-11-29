package ru.shortener;

import java.awt.Desktop;
import java.net.URI;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        ShortcutLink service = new DefaultShortcutLink();
        Scanner scanner = new Scanner(System.in);

        UUID userId = null;

        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(
                service::removeExpired,
                0, 10, TimeUnit.SECONDS
        );

        try {
            while (true) {

                System.out.println("\n=== URL Shortener ===");
                System.out.println("1. Создать короткую ссылку");
                System.out.println("2. Перейти по ссылке");
                System.out.println("3. Мои ссылки");
                System.out.println("4. Изменить лимит");
                System.out.println("5. Удалить ссылку");
                System.out.println("6. Войти по UUID");
                System.out.println("7. Новый пользователь");
                System.out.println("0. Выход");
                System.out.print("Выберите действие: ");

                String choice = scanner.nextLine();

                try {
                    switch (choice) {

                        case "1" -> {
                            System.out.print("Введите URL: ");
                            String url = scanner.nextLine();

                            System.out.print("Лимит переходов (Enter — по умолчанию): ");
                            String limitInput = scanner.nextLine().trim();

                            long limit = limitInput.isEmpty()
                                    ? Config.getDefaultLimit()
                                    : Long.parseLong(limitInput);

                            var result = service.create(
                                    url, userId, limit);

                            userId = result.userId();

                            System.out.println("Ваш UUID: " + userId);
                            System.out.println(
                                    "Короткая ссылка: " + result.shortcut());
                        }

                        case "2" -> {
                            System.out.print("Введите короткую ссылку: ");
                            var result = service.resolve(
                                    scanner.nextLine());

                            if (result.error() != null) {
                                System.out.println(result.error());
                            } else {
                                System.out.println(
                                        "Переход: " + result.originalLink());

                                Desktop.getDesktop().browse(
                                        new URI(result.originalLink()));
                            }
                        }

                        case "3" -> {
                            var links = service.getUserLinks(userId);

                            if (links.isEmpty()) {
                                System.out.println("У вас нет ссылок");
                            }

                            for (ShortLink link : links) {
                                System.out.println(
                                        "short.local/" + link.shortCode()
                                                + " -> " + link.originalUrl()
                                                + " | Осталось переходов: "
                                                + link.remainingClicks().get()
                                                + " | Действует до: "
                                                + link.expiresAt());
                            }
                        }

                        case "4" -> {
                            System.out.print("Короткая ссылка: ");
                            String shortcut = scanner.nextLine();

                            System.out.print("Новый лимит: ");
                            long limit = Long.parseLong(
                                    scanner.nextLine());

                            boolean updated = service.updateLimit(
                                    shortcut, userId, limit);

                            System.out.println(updated
                                    ? "Лимит изменён"
                                    : "Не удалось изменить лимит");
                        }

                        case "5" -> {
                            System.out.print("Короткая ссылка: ");

                            boolean deleted = service.delete(
                                    scanner.nextLine(), userId);

                            System.out.println(deleted
                                    ? "Ссылка удалена"
                                    : "Ссылка не найдена или нет доступа");
                        }

                        case "6" -> {
                            System.out.print("Введите UUID: ");
                            userId = UUID.fromString(
                                    scanner.nextLine());

                            System.out.println("Текущий UUID: " + userId);
                        }

                        case "7" -> {
                            userId = null;
                            System.out.println(
                                    "UUID будет создан при сокращении ссылки");
                        }

                        case "0" -> {
                            System.out.println("До свидания!");
                            return;
                        }

                        default -> System.out.println(
                                "Неизвестная команда");
                    }

                } catch (Exception e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }

        } finally {
            scheduler.shutdownNow();
            scanner.close();
        }
    }
}