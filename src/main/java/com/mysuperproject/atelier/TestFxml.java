package com.mysuperproject.atelier;

import javafx.fxml.FXMLLoader;
import javafx.application.Platform;

public class TestFxml {
    public static void main(String[] args) {
        Platform.startup(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(TestFxml.class.getResource("/com/mysuperproject/atelier/view/main_view.fxml"));
                loader.load();
                System.out.println("SUCCESS!");
                System.exit(0);
            } catch (Exception e) {
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
}
