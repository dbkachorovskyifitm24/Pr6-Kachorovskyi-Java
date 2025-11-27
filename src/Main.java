import java.util.Objects;

/*
 * ========================================================================
 * Головний "зовнішній" клас для демонстрації
 * * ВАЖЛИВО: Змінено з 'public class' на 'class',
 * щоб уникнути помилки компіляції у файлі Main.java
 * ========================================================================
 */

/**
 * AuthManager - зовнішній клас, що керує логікою автентифікації.
 */
class AuthManager { // <--- ВИПРАВЛЕНО ТУТ (прибрано 'public')

    private int maxLoginAttempts;
    private int currentAttempts;

    public AuthManager(int maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
        this.currentAttempts = 0;
    }

    /*
     * ========================================================================
     * ЗАВДАННЯ 1: ВНУТРІШНІЙ КЛАС (NON-STATIC)
     * Використовує стан зовнішнього класу (maxLoginAttempts).
     * ========================================================================
     */

    /**
     * Внутрішній клас LoginAttempt.
     * Він має повний доступ до полів (навіть private)
     * зовнішнього класу AuthManager.
     */
    public class LoginAttempt {

        public boolean login(String username, String password) {
            // Використання стану зовнішнього класу
            if (currentAttempts >= maxLoginAttempts) {
                System.out.println("  [Inner Class] Помилка: Перевищено ліміт спроб входу.");
                return false;
            }

            // Імітація перевірки
            if (Objects.equals(username, "admin") && Objects.equals(password, "pass123")) {
                System.out.println("  [Inner Class] Успішний вхід!");
                currentAttempts = 0; // Скидання стану зовнішнього класу
                return true;
            } else {
                currentAttempts++; // Зміна стану зовнішнього класу
                System.out.printf("  [Inner Class] Невірний логін/пароль. Залишилось спроб: %d\n",
                        maxLoginAttempts - currentAttempts);
                return false;
            }
        }
    }

    /**
     * Метод зовнішнього класу, що створює та повертає екземпляр
     * внутрішнього класу.
     */
    public LoginAttempt getLoginHandler() {
        return new LoginAttempt();
    }


    /*
     * ========================================================================
     * ЗАВДАННЯ 2: СТАТИЧНИЙ ВКЛАДЕНИЙ КЛАС
     * Використовується для утилітарних задач, НЕ має доступу
     * до полів екземпляра AuthManager (до maxLoginAttempts, currentAttempts).
     * ========================================================================
     */

    /**
     * Статичний вкладений клас для перевірки складності пароля.
     * Це просто "контейнер" для утилітарних методів.
     */
    public static class PasswordValidator {

        public static boolean isStrongEnough(String password) {
            if (password == null || password.length() < 8) {
                return false; // Занадто короткий
            }
            // Імітація перевірки наявності цифри
            boolean hasDigit = password.matches(".*\\d.*");
            return hasDigit;
        }
    }


    /*
     * ========================================================================
     * ЗАВДАННЯ 3: АНОНІМНИЙ КЛАС ТА ЛЯМБДА
     * ========================================================================
     */

    // Інтерфейс для демонстрації
    @FunctionalInterface
    interface TaskRunner {
        void runTask(String taskName);
    }

    /**
     * Метод, що приймає реалізацію інтерфейсу TaskRunner.
     */
    public void executeTask(String name, TaskRunner runner) {
        System.out.println("  Виконується завдання: " + name);
        runner.runTask(name);
    }
}


/*
 * ========================================================================
 * КЛАС ДЛЯ ЗАПУСКУ ДЕМОНСТРАЦІЇ
 * * ВАЖЛИВО: Змінено на 'public class Main',
 * щоб відповідати назві файлу 'Main.java'.
 * ========================================================================
 */
public class Main { // <--- ВИПРАВЛЕНО ТУТ (додано 'public')
    public static void main(String[] args) {

        System.out.println("--- Завдання 1: Демонстрація Внутрішнього класу (Inner Class) ---");
        AuthManager auth = new AuthManager(3); // 3 спроби
        // Створюємо екземпляр внутрішнього класу через метод зовнішнього
        AuthManager.LoginAttempt loginHandler = auth.getLoginHandler();

        loginHandler.login("user", "wrong"); // Спроба 1
        loginHandler.login("admin", "wrong"); // Спроба 2
        loginHandler.login("admin", "pass123"); // Успіх


        System.out.println("\n--- Завдання 2: Демонстрація Статичного Вкладеного класу ---");
        // Викликаємо статичний метод утилітарного класу
        // Нам НЕ потрібен екземпляр AuthManager
        boolean check1 = AuthManager.PasswordValidator.isStrongEnough("short");
        boolean check2 = AuthManager.PasswordValidator.isStrongEnough("long_password_123");
        System.out.println("  Перевірка пароля 'short': " + (check1 ? "OK" : "Слабкий"));
        System.out.println("  Перевірка пароля 'long_password_123': " + (check2 ? "OK" : "Слабкий"));


        System.out.println("\n--- Завдання 3: Демонстрація Анонімного класу vs Лямбда ---");
        AuthManager taskManager = new AuthManager(0);

        // 1. Використання АНОНІМНОГО КЛАСУ (старий, громіздкий синтаксис)
        System.out.println("\n  [Анонімний клас]:");
        taskManager.executeTask("Cleanup", new AuthManager.TaskRunner() {
            @Override
            public void runTask(String taskName) {
                System.out.println("    ... " + taskName + " завершено (через анонімний клас).");
            }
        });

        // 2. Використання ЛЯМБДА-ВИРАЗУ (сучасний, короткий синтаксис)
        System.out.println("\n  [Лямбда-вираз]:");
        taskManager.executeTask("Backup", (taskName) -> {
            System.out.println("    ... " + taskName + " завершено (через лямбда-вираз).");
        });
    }
}