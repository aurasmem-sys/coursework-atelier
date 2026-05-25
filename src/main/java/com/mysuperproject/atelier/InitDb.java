package com.mysuperproject.atelier;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class InitDb {
    public static void main(String[] args) {
        try {
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get("atelier.db"));
            initializeGracefully();
            System.out.println("База даних успішно перестворена вручну!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void initializeGracefully() {
        String dbFile = "atelier.db";
        String url = "jdbc:sqlite:" + dbFile;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT count(*) FROM sqlite_master WHERE type='table' AND name='users'");
            rs.next();
            int count = rs.getInt(1);
            if (count == 0) {
                System.out.println("Базу даних не знайдено або вона порожня. Починаю ініціалізацію...");
                executeSqlFile(stmt, "/db/DDL.sql");
                System.out.println("DDL виконано успішно (таблиці створено).");
                
                // Створимо адміна та працівників
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Admin', 'Admin', 'admin@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Олег', 'Кравець', 'master@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MASTER', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Анна', 'Модельєр', 'anna@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MASTER', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Іван', 'Закрійник', 'ivan@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MASTER', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Олена', 'Приймальник', 'reception@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'RECEPTIONIST', 1)");

                // Клієнти
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Марія', 'Коваленко', '+380501234567', 'maria@ukr.net')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Олександр', 'Петренко', '+380671234567', 'alex@gmail.com')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Ірина', 'Мельник', '+380931234567', 'irina@gmail.com')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Віктор', 'Ткаченко', '+380631234567', 'victor@gmail.com')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Катерина', 'Бойко', '+380991234567', 'kate@ukr.net')");

                // Мірки клієнтів
                stmt.executeUpdate("INSERT INTO measurement_sets (client_id, chest, waist, hips, height) VALUES (1, 90.5, 65.0, 92.0, 165.0)");
                stmt.executeUpdate("INSERT INTO measurement_sets (client_id, chest, waist, hips, height) VALUES (3, 85.0, 60.0, 88.0, 170.0)");
                
                // Матеріали
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Бавовна (Біла)', 'м', 100.00, 150.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Шовк (Чорний)', 'м', 50.00, 450.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Гудзики металеві', 'шт', 500.00, 15.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Блискавка (50см)', 'шт', 200.00, 40.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Денім (Синій)', 'м', 80.00, 300.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Льон (Натуральний)', 'м', 60.00, 250.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Нитки армовані', 'шт', 1000.00, 25.00)");

                // Послуги
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Пошиття сукні (вечірньої)', 'Індивідуальне пошиття складної вечірньої сукні', 2500.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Ремонт штанів', 'Вкорочення довжини, заміна блискавки', 250.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Пошиття чоловічого костюма', 'Піджак та брюки', 4500.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Заміна підкладки', 'Заміна підкладки у пальто або куртці', 800.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Пошиття спідниці', 'Класична спідниця-олівець', 900.00)");

                // Замовлення
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (1, 2, 'NEW', 3400.00, '2026-05-20T10:00:00')");
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (2, 3, 'IN_PROGRESS', 290.00, '2026-05-21T11:30:00')");
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (3, 4, 'COMPLETED', 1275.00, '2026-05-22T14:15:00')");
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (4, 2, 'NEW', 5400.00, '2026-05-23T09:45:00')");

                // Order Items (Послуги в замовленнях)
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (1, 1, 1, 2500.00)");
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (2, 2, 1, 250.00)");
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (3, 5, 1, 900.00)");
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (4, 3, 1, 4500.00)");

                // Material Usage (Списання матеріалів)
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (1, 2, 2.0)"); 
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (2, 4, 1.0)"); 
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (3, 6, 1.5)"); 
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (4, 5, 3.0)");
            } else {
                System.out.println("База даних вже існує та готова до роботи.");
            }
        } catch (Exception e) {
            System.err.println("Помилка ініціалізації бази даних: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void executeSqlFile(Statement stmt, String resourcePath) throws Exception {
        InputStream is = InitDb.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new RuntimeException("Не знайдено файл SQL: " + resourcePath);
        }
        Scanner scanner = new Scanner(is, StandardCharsets.UTF_8).useDelimiter("\\A");
        String sqlContent = scanner.hasNext() ? scanner.next() : "";
        if (!sqlContent.trim().isEmpty()) {
            stmt.executeUpdate(sqlContent);
        }
    }
}
