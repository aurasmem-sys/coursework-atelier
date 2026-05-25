package com.mysuperproject.atelier.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import java.util.prefs.Preferences;

public class SceneManager {

    private static Stage primaryStage;
    private static boolean isDarkTheme = false;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
        try {
            javafx.scene.image.Image icon = new javafx.scene.image.Image(SceneManager.class.getResourceAsStream("/images/icon.png"));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("РќРµ РІРґР°Р»РѕСЃСЏ Р·Р°РІР°РЅС‚Р°Р¶РёС‚Рё С–РєРѕРЅРєСѓ: " + e.getMessage());
        }
    }

    public static void applySavedTheme() {
        isDarkTheme = Preferences.userNodeForPackage(SceneManager.class).getBoolean("isDarkTheme", false);
        setTheme(isDarkTheme);
    }

    public static void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        setTheme(isDarkTheme);
        Preferences.userNodeForPackage(SceneManager.class).putBoolean("isDarkTheme", isDarkTheme);
    }

    private static void setTheme(boolean dark) {
        if (dark) {
            Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        } else {
            Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        }
    }

    public static void switchScene(String fxmlPath, String title, int width, int height) {
        try {
            // Р—Р°РІР°РЅС‚Р°Р¶СѓС”РјРѕ СЂРѕР·РјС–С‚РєСѓ РµРєСЂР°РЅСѓ Р· FXML С„Р°Р№Р»Сѓ
            FXMLLoader fxmlLoader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
            Parent root = fxmlLoader.load();
            
            primaryStage.setTitle(title);
            
            if (primaryStage.getScene() == null) {
                // РЇРєС‰Рѕ С†Рµ СЃР°РјРёР№ РїРµСЂС€РёР№ Р·Р°РїСѓСЃРє - СЃС‚РІРѕСЂСЋС”РјРѕ РЅРѕРІСѓ СЃС†РµРЅСѓ С– СЂРѕР·С‚СЏРіСѓС”РјРѕ РЅР° РІРµСЃСЊ РµРєСЂР°РЅ
                Scene scene = new Scene(root);
                scene.getStylesheets().add(SceneManager.class.getResource("/styles.css").toExternalForm());
                primaryStage.setScene(scene);
                primaryStage.setMaximized(true);
            } else {
                // РЇРєС‰Рѕ РІС–РєРЅРѕ РІР¶Рµ С”, РїСЂРѕСЃС‚Рѕ РјС–РЅСЏС”РјРѕ "РЅР°С‡РёРЅРєСѓ" (root), С‰РѕР± РІС–РєРЅРѕ РЅРµ РјРѕСЂРіР°Р»Рѕ С– РЅРµ Р·Р±РёРІР°РІСЃСЏ СЂРѕР·РјС–СЂ
                primaryStage.getScene().setRoot(root);
                if (!primaryStage.getScene().getStylesheets().contains(SceneManager.class.getResource("/styles.css").toExternalForm())) {
                    primaryStage.getScene().getStylesheets().add(SceneManager.class.getResource("/styles.css").toExternalForm());
                }
            }
            
            if (!primaryStage.isShowing()) {
                primaryStage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("РџРѕРјРёР»РєР° Р·Р°РІР°РЅС‚Р°Р¶РµРЅРЅСЏ РµРєСЂР°РЅСѓ: " + e.getMessage(), e);
        }
    }
}
