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
            System.out.println("Р‘Р°Р·Р° РґР°РЅРёС… СѓСЃРїС–С€РЅРѕ РїРµСЂРµСЃС‚РІРѕСЂРµРЅР° РІСЂСѓС‡РЅСѓ!");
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
                System.out.println("Р‘Р°Р·Сѓ РґР°РЅРёС… РЅРµ Р·РЅР°Р№РґРµРЅРѕ Р°Р±Рѕ РІРѕРЅР° РїРѕСЂРѕР¶РЅСЏ. РџРѕС‡РёРЅР°СЋ С–РЅС–С†С–Р°Р»С–Р·Р°С†С–СЋ...");
                executeSqlFile(stmt, "/db/DDL.sql");
                System.out.println("DDL РІРёРєРѕРЅР°РЅРѕ СѓСЃРїС–С€РЅРѕ (С‚Р°Р±Р»РёС†С– СЃС‚РІРѕСЂРµРЅРѕ).");
                
                // РЎС‚РІРѕСЂРёРјРѕ Р°РґРјС–РЅР° С‚Р° РїСЂР°С†С–РІРЅРёРєС–РІ
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Admin', 'Admin', 'admin@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('РћР»РµРі', 'РљСЂР°РІРµС†СЊ', 'master@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MASTER', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('РђРЅРЅР°', 'РњРѕРґРµР»СЊС”СЂ', 'anna@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MASTER', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('Р†РІР°РЅ', 'Р—Р°РєСЂС–Р№РЅРёРє', 'ivan@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MASTER', 1)");
                stmt.executeUpdate("INSERT INTO users (first_name, last_name, email, password, role, is_email_verified) VALUES ('РћР»РµРЅР°', 'РџСЂРёР№РјР°Р»СЊРЅРёРє', 'reception@atelier.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'RECEPTIONIST', 1)");

                // РљР»С–С”РЅС‚Рё
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('РњР°СЂС–СЏ', 'РљРѕРІР°Р»РµРЅРєРѕ', '+380501234567', 'maria@ukr.net')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('РћР»РµРєСЃР°РЅРґСЂ', 'РџРµС‚СЂРµРЅРєРѕ', '+380671234567', 'alex@gmail.com')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Р†СЂРёРЅР°', 'РњРµР»СЊРЅРёРє', '+380931234567', 'irina@gmail.com')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('Р’С–РєС‚РѕСЂ', 'РўРєР°С‡РµРЅРєРѕ', '+380631234567', 'victor@gmail.com')");
                stmt.executeUpdate("INSERT INTO clients (first_name, last_name, phone_number, email) VALUES ('РљР°С‚РµСЂРёРЅР°', 'Р‘РѕР№РєРѕ', '+380991234567', 'kate@ukr.net')");

                // РњС–СЂРєРё РєР»С–С”РЅС‚С–РІ
                stmt.executeUpdate("INSERT INTO measurement_sets (client_id, chest, waist, hips, height) VALUES (1, 90.5, 65.0, 92.0, 165.0)");
                stmt.executeUpdate("INSERT INTO measurement_sets (client_id, chest, waist, hips, height) VALUES (3, 85.0, 60.0, 88.0, 170.0)");
                
                // РњР°С‚РµСЂС–Р°Р»Рё
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Р‘Р°РІРѕРІРЅР° (Р‘С–Р»Р°)', 'Рј', 100.00, 150.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('РЁРѕРІРє (Р§РѕСЂРЅРёР№)', 'Рј', 50.00, 450.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Р“СѓРґР·РёРєРё РјРµС‚Р°Р»РµРІС–', 'С€С‚', 500.00, 15.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Р‘Р»РёСЃРєР°РІРєР° (50СЃРј)', 'С€С‚', 200.00, 40.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Р”РµРЅС–Рј (РЎРёРЅС–Р№)', 'Рј', 80.00, 300.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('Р›СЊРѕРЅ (РќР°С‚СѓСЂР°Р»СЊРЅРёР№)', 'Рј', 60.00, 250.00)");
                stmt.executeUpdate("INSERT INTO materials (material_name, unit, stock_quantity, price_per_unit) VALUES ('РќРёС‚РєРё Р°СЂРјРѕРІР°РЅС–', 'С€С‚', 1000.00, 25.00)");

                // РџРѕСЃР»СѓРіРё
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('РџРѕС€РёС‚С‚СЏ СЃСѓРєРЅС– (РІРµС‡С–СЂРЅСЊРѕС—)', 'Р†РЅРґРёРІС–РґСѓР°Р»СЊРЅРµ РїРѕС€РёС‚С‚СЏ СЃРєР»Р°РґРЅРѕС— РІРµС‡С–СЂРЅСЊРѕС— СЃСѓРєРЅС–', 2500.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Р РµРјРѕРЅС‚ С€С‚Р°РЅС–РІ', 'Р’РєРѕСЂРѕС‡РµРЅРЅСЏ РґРѕРІР¶РёРЅРё, Р·Р°РјС–РЅР° Р±Р»РёСЃРєР°РІРєРё', 250.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('РџРѕС€РёС‚С‚СЏ С‡РѕР»РѕРІС–С‡РѕРіРѕ РєРѕСЃС‚СЋРјР°', 'РџС–РґР¶Р°Рє С‚Р° Р±СЂСЋРєРё', 4500.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('Р—Р°РјС–РЅР° РїС–РґРєР»Р°РґРєРё', 'Р—Р°РјС–РЅР° РїС–РґРєР»Р°РґРєРё Сѓ РїР°Р»СЊС‚Рѕ Р°Р±Рѕ РєСѓСЂС‚С†С–', 800.00)");
                stmt.executeUpdate("INSERT INTO services (service_name, description, base_price) VALUES ('РџРѕС€РёС‚С‚СЏ СЃРїС–РґРЅРёС†С–', 'РљР»Р°СЃРёС‡РЅР° СЃРїС–РґРЅРёС†СЏ-РѕР»С–РІРµС†СЊ', 900.00)");

                // Р—Р°РјРѕРІР»РµРЅРЅСЏ
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (1, 2, 'NEW', 3400.00, '2026-05-20T10:00:00')");
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (2, 3, 'IN_PROGRESS', 290.00, '2026-05-21T11:30:00')");
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (3, 4, 'COMPLETED', 1275.00, '2026-05-22T14:15:00')");
                stmt.executeUpdate("INSERT INTO orders (client_id, assigned_master_id, status, total_price, order_date) VALUES (4, 2, 'NEW', 5400.00, '2026-05-23T09:45:00')");

                // Order Items (РџРѕСЃР»СѓРіРё РІ Р·Р°РјРѕРІР»РµРЅРЅСЏС…)
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (1, 1, 1, 2500.00)");
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (2, 2, 1, 250.00)");
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (3, 5, 1, 900.00)");
                stmt.executeUpdate("INSERT INTO order_items (order_id, service_id, quantity, actual_price) VALUES (4, 3, 1, 4500.00)");

                // Material Usage (РЎРїРёСЃР°РЅРЅСЏ РјР°С‚РµСЂС–Р°Р»С–РІ)
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (1, 2, 2.0)"); 
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (2, 4, 1.0)"); 
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (3, 6, 1.5)"); 
                stmt.executeUpdate("INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (4, 5, 3.0)");
            } else {
                System.out.println("Р‘Р°Р·Р° РґР°РЅРёС… РІР¶Рµ С–СЃРЅСѓС” С‚Р° РіРѕС‚РѕРІР° РґРѕ СЂРѕР±РѕС‚Рё.");
            }
        } catch (Exception e) {
            System.err.println("РџРѕРјРёР»РєР° С–РЅС–С†С–Р°Р»С–Р·Р°С†С–С— Р±Р°Р·Рё РґР°РЅРёС…: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void executeSqlFile(Statement stmt, String resourcePath) throws Exception {
        InputStream is = InitDb.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new RuntimeException("РќРµ Р·РЅР°Р№РґРµРЅРѕ С„Р°Р№Р» SQL: " + resourcePath);
        }
        Scanner scanner = new Scanner(is, StandardCharsets.UTF_8).useDelimiter("\\A");
        String sqlContent = scanner.hasNext() ? scanner.next() : "";
        if (!sqlContent.trim().isEmpty()) {
            stmt.executeUpdate(sqlContent);
        }
    }
}
