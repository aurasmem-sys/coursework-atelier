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

        // Р—Р±РµСЂС–РіР°С”РјРѕ Р‘Р” РІ РїР°РїС†С– РєРѕСЂРёСЃС‚СѓРІР°С‡Р°, С‰РѕР± С–РЅСЃС‚Р°Р»СЏС‚РѕСЂ РјР°РІ С‚СѓРґРё РґРѕСЃС‚СѓРї РЅР° Р·Р°РїРёСЃ
        String userHome = System.getProperty("user.home");
        Path appDir = Paths.get(userHome, ".atelier_system");
        File dbFile = new File(appDir.toFile(), "atelier.db");

        try {
            if (!appDir.toFile().exists()) {
                appDir.toFile().mkdirs();
            }

            // РЇРєС‰Рѕ Р‘Р” РЅРµ С–СЃРЅСѓС” (РїРµСЂС€РёР№ Р·Р°РїСѓСЃРє), РєРѕРїС–СЋС”РјРѕ Р·Р°РїРѕРІРЅРµРЅСѓ Р‘Р” Р· СЂРµСЃСѓСЂСЃС–РІ
            if (!dbFile.exists()) {
                try (InputStream is = DbConfig.class.getResourceAsStream("/db/atelier.db")) {
                    if (is != null) {
                        Files.copy(is, dbFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        System.out.println("Р‘Р°Р·Сѓ РґР°РЅРёС… СѓСЃРїС–С€РЅРѕ СЃРєРѕРїС–Р№РѕРІР°РЅРѕ Сѓ: " + dbFile.getAbsolutePath());
                    } else {
                        System.err.println("РџРѕРјРёР»РєР°: РЅРµ Р·РЅР°Р№РґРµРЅРѕ С€Р°Р±Р»РѕРЅРЅСѓ Р±Р°Р·Сѓ РґР°РЅРёС… Сѓ СЂРµСЃСѓСЂСЃР°С…!");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        dbUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();
        return dbUrl;
    }
}
