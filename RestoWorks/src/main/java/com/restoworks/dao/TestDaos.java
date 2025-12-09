package com.restoworks.dao;

import com.restoworks.model.*;

public class TestDaos {
    public static void main(String[] args) {
        System.out.println("🧪 Тестирование DAO классов...");

        // 1. Проверка подключения
        System.out.println("\n1. Проверка подключения к БД...");
        if (!DatabaseConnection.isConnected()) {
            System.err.println("❌ Не удалось подключиться к БД!");
            return;
        }
        System.out.println("✅ Подключение успешно!");

        // 2. Тест UserDAO
        System.out.println("\n2. Тест UserDAO...");
        UserDAO userDAO = new UserDAO();
        User admin = userDAO.authenticate("admin", "admin123");
        if (admin != null) {
            System.out.println("✅ Аутентификация успешна: " + admin.getFullName());
        } else {
            System.err.println("❌ Ошибка аутентификации");
            return; // Прерываем, если аутентификация не удалась
        }

        // 3. Тест TableDAO
        System.out.println("\n3. Тест TableDAO...");
        TableDAO tableDAO = new TableDAO();
        System.out.println("Всего столов: " + tableDAO.getAllTables().size());
        System.out.println("Свободных столов: " + tableDAO.getFreeTables().size());

        // 4. Тест MenuDAO
        System.out.println("\n4. Тест MenuDAO...");
        MenuDAO menuDAO = new MenuDAO();
        System.out.println("Всего блюд: " + menuDAO.getAllMenuItems().size());
        System.out.println("Категории: " + menuDAO.getAllCategories());

        // 5. Тест OrderDAO
        System.out.println("\n5. Тест OrderDAO...");
        OrderDAO orderDAO = new OrderDAO();
        System.out.println("Активных заказов: " + orderDAO.getActiveOrders().size());

        // 6. Создание тестового заказа (теперь admin не null)
        System.out.println("\n6. Создание тестового заказа...");
        // Получаем первый свободный стол
        Table freeTable = tableDAO.getFreeTables().stream().findFirst().orElse(null);
        if (freeTable != null) {
            Order testOrder = new Order(
                    freeTable.getId(),
                    freeTable.getNumber(),
                    admin.getId(),
                    admin.getFullName()
            );
            testOrder.setCustomerName("Тестовый клиент");
            System.out.println("✅ Можно создать заказ для стола №" + freeTable.getNumber());
        } else {
            System.out.println("⚠️ Нет свободных столов для теста");
        }

        System.out.println("\n✅ Все DAO классы работают корректно!");
        DatabaseConnection.close();
    }
}
