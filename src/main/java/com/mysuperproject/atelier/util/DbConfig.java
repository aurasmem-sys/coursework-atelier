package com.mysuperproject.atelier.util;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class DbConfig {
    private static String dbUrl = null;

    public static String getDbUrl() {
        if (dbUrl != null) return dbUrl;

        // Зберігаємо БД в папці користувача, щоб інсталятор мав туди доступ на запис
        String userHome = System.getProperty("user.home");
        Path appDir = Paths.get(userHome, ".atelier_system");
        File dbFile = new File(appDir.toFile(), "atelier.db");

        try {
            if (!appDir.toFile().exists()) {
                appDir.toFile().mkdirs();
            }

            // Якщо БД не існує (перший запуск), копіюємо заповнену БД з ресурсів
            if (!dbFile.exists()) {
                try (InputStream is = DbConfig.class.getResourceAsStream("/db/atelier.db")) {
                    if (is != null) {
                        Files.copy(is, dbFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        System.out.println("Базу даних успішно скопійовано у: " + dbFile.getAbsolutePath());
                    } else {
                        System.err.println("Помилка: не знайдено шаблонну базу даних у ресурсах!");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Fix Windows paths for SQLite JDBC
        String pathStr = dbFile.getAbsolutePath().replace("\\", "/");
        dbUrl = "jdbc:sqlite:" + pathStr;
        return dbUrl;
    }
}
