package com.mysuperproject.atelier;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AtelierApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // РџС–РґС‚СЏРіСѓС”РјРѕ Р·Р±РµСЂРµР¶РµРЅСѓ С‚РµРјСѓ (СЃРІС–С‚Р»Сѓ Р°Р±Рѕ С‚РµРјРЅСѓ), С‰РѕР± РЅРµ СЃРєРёРґР°Р»Р°СЃСЊ РїСЂРё РїРµСЂРµР·Р°РїСѓСЃРєСѓ
        com.mysuperproject.atelier.view.SceneManager.applySavedTheme();
        
        // Р—Р±РµСЂС–РіР°С”РјРѕ РіРѕР»РѕРІРЅРµ РІС–РєРЅРѕ, С‰РѕР± РїРѕС‚С–Рј РІ РЅСЊРѕРјСѓ РјС–РЅСЏС‚Рё СЃС†РµРЅРё (РµРєСЂР°РЅРё)
        com.mysuperproject.atelier.view.SceneManager.setPrimaryStage(primaryStage);
        
        // РџР•Р Р•Р’Р†Р РљРђ Р‘РђР—Р Р”РђРќРРҐ (СЃС‚РІРѕСЂРёС‚СЊ, СЏРєС‰Рѕ РєРѕСЂРёСЃС‚СѓРІР°С‡ С—С— РІРёРґР°Р»РёРІ)
        com.mysuperproject.atelier.InitDb.initializeGracefully();
        
        // РџРµСЂС€РёРј РґС–Р»РѕРј Р·Р°РїСѓСЃРєР°С”РјРѕ РІС–РєРЅРѕ Р»РѕРіС–РЅСѓ
        com.mysuperproject.atelier.view.SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Р’С…С–Рґ РІ СЃРёСЃС‚РµРјСѓ", 400, 600);
    }

    public static void main(String[] args) {
        // РЎС‚Р°РЅРґР°СЂС‚РЅРёР№ Р·Р°РїСѓСЃРє JavaFX РїСЂРѕРіСЂР°РјРё
        launch(args);
    }
}
