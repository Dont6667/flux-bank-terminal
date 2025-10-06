package com.banking.terminal.console;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Component
public class TerminalConsole {

    private final Scanner scanner;
    private final BufferedReader reader;

    public TerminalConsole() {
        this.scanner = new Scanner(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        this.reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    }

    public void printHeader() {
        clearScreen();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    БАНКОВСКИЙ ТЕРМИНАЛ                      ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Добро пожаловать в систему банковских операций!            ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    public void printMainMenu() {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                        ГЛАВНОЕ МЕНЮ                        │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Вставить карту                                         │");
        System.out.println("│  2. Регистрация новой карты                               │");
        System.out.println("│  3. Покупки в магазине                                    │");
        System.out.println("│  4. Выход                                                  │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("Выберите операцию (1-4): ");
    }

    public void printCardMenu() {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                      ОПЕРАЦИИ С КАРТОЙ                     │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Проверить баланс                                        │");
        System.out.println("│  2. Снять наличные                                          │");
        System.out.println("│  3. Пополнить счет                                          │");
        System.out.println("│  4. Перевести средства                                      │");
        System.out.println("│  5. Получить выписку                                        │");
        System.out.println("│  6. Изменить PIN код                                       │");
        System.out.println("│  7. Заблокировать карту                                    │");
        System.out.println("│  8. Вернуть карту                                          │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("Выберите операцию (1-8): ");
    }

    public void printLanguageMenu() {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                      ВЫБОР ЯЗЫКА                           │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Русский                                                │");
        System.out.println("│  2. English                                                │");
        System.out.println("│  3. Українська                                             │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("Выберите язык (1-3): ");
    }

    public void printMessage(String message) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│ " + String.format("%-61s", message) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public void printError(String error) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│ ⚠️  ОШИБКА: " + String.format("%-50s", error) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public void printSuccess(String message) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│ ✅ " + String.format("%-58s", message) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public void printBalance(String accountNumber, String balance) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    ИНФОРМАЦИЯ О СЧЕТЕ                      │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│ Счет: " + String.format("%-54s", accountNumber) + " │");
        System.out.println("│ Баланс: " + String.format("%-52s", balance + " ₽") + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public void printTransaction(String type, String amount, String status) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    ТРАНЗАКЦИЯ                                │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│ Тип: " + String.format("%-55s", type) + " │");
        System.out.println("│ Сумма: " + String.format("%-53s", amount + " ₽") + " │");
        System.out.println("│ Статус: " + String.format("%-52s", status) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public String readInput() {
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            return "";
        }
    }

    public String readInput(String prompt) {
        System.out.print(prompt);
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            return "";
        }
    }

    public String readPassword() {
        System.out.print("Введите PIN код: ");
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            return "";
        }
    }

    public String readCardNumber() {
        System.out.print("Введите номер карты: ");
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            return "";
        }
    }

    public String readAmount() {
        System.out.print("Введите сумму: ");
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            return "";
        }
    }

    public String readAccountNumber() {
        System.out.print("Введите номер счета получателя: ");
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            return "";
        }
    }

    public void waitForEnter() {
        System.out.print("Нажмите Enter для продолжения...");
        try {
            reader.readLine();
        } catch (IOException e) {
            // Игнорируем ошибку
        }
    }

    public void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // Если не удается очистить экран, просто выводим пустые строки
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    public void printLoading() {
        System.out.print("Обработка");
        for (int i = 0; i < 3; i++) {
            try {
                Thread.sleep(500);
                System.out.print(".");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println();
    }

    public void printReceipt(String receipt) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                        ЧЕК                                │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        String[] lines = receipt.split("\n");
        for (String line : lines) {
            System.out.println("│ " + String.format("%-61s", line) + " │");
        }
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public void close() {
        scanner.close();
        try {
            reader.close();
        } catch (IOException e) {
            // Игнорируем ошибку
        }
    }
}
