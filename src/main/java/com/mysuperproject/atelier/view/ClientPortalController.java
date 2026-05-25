package com.mysuperproject.atelier.view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.geometry.Pos;
import java.util.List;
import com.mysuperproject.atelier.entity.Client;
import com.mysuperproject.atelier.entity.Order;
import com.mysuperproject.atelier.repository.ClientRepository;
import com.mysuperproject.atelier.repository.OrderRepository;
import com.mysuperproject.atelier.util.UserSession;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClientPortalController {

    @FXML private Label welcomeLabel;
    @FXML private VBox ordersContainer;
    @FXML private TextField phoneSearchField;

    private Client currentClient;

    @FXML
    public void initialize() {
        welcomeLabel.setText("РџРѕСЂС‚Р°Р» РґР»СЏ РєР»С–С”РЅС‚С–РІ (Р±РµР· Р°РІС‚РѕСЂРёР·Р°С†С–С—)");
        
        Label noOrdersLabel = new Label("Р’РІРµРґС–С‚СЊ РІР°С€ РЅРѕРјРµСЂ С‚РµР»РµС„РѕРЅСѓ РІРёС‰Рµ С‚Р° РЅР°С‚РёСЃРЅС–С‚СЊ 'Р—РЅР°Р№С‚Рё РјРѕС— Р·Р°РјРѕРІР»РµРЅРЅСЏ'.");
        noOrdersLabel.setStyle("-fx-text-fill: -color-fg-muted;");
        ordersContainer.getChildren().add(noOrdersLabel);
    }

    @FXML
    public void onSearchOrders() {
        String phone = phoneSearchField.getText();
        if (phone == null || phone.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "РџРѕРјРёР»РєР°", "Р‘СѓРґСЊ Р»Р°СЃРєР°, РІРІРµРґС–С‚СЊ РЅРѕРјРµСЂ С‚РµР»РµС„РѕРЅСѓ.");
            return;
        }

        ClientRepository clientRepo = new ClientRepository();
        currentClient = clientRepo.findAll().stream()
                .filter(c -> phone.equals(c.getPhoneNumber()))
                .findFirst().orElse(null);

        if (currentClient != null) {
            welcomeLabel.setText("Р’С–С‚Р°С”РјРѕ, " + currentClient.getFirstName() + "!");
            loadClientOrders(currentClient.getId());
        } else {
            showAlert(Alert.AlertType.INFORMATION, "РљР»С–С”РЅС‚Р° РЅРµ Р·РЅР°Р№РґРµРЅРѕ", "Р—Р°РјРѕРІР»РµРЅСЊ РґР»СЏ С‚Р°РєРѕРіРѕ РЅРѕРјРµСЂР° С‚РµР»РµС„РѕРЅСѓ РЅРµ Р·РЅР°Р№РґРµРЅРѕ.");
            ordersContainer.getChildren().clear();
        }
    }
    
    @FXML
    public void onBookConsultation() {
        if (currentClient == null) {
            // РЎС‚РІРѕСЂСЋС”РјРѕ С‚РёРјС‡Р°СЃРѕРІРѕРіРѕ РєР»С–С”РЅС‚Р°, СЏРєС‰Рѕ РЅРѕРјРµСЂР° РЅРµРјР°С” РІ Р±Р°Р·С–
            String phone = phoneSearchField.getText();
            if (phone == null || phone.trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "РџРѕРјРёР»РєР°", "Р©РѕР± Р·Р°РїРёСЃР°С‚РёСЃСЏ РЅР° РєРѕРЅСЃСѓР»СЊС‚Р°С†С–СЋ, РІРІРµРґС–С‚СЊ РІР°С€ РЅРѕРјРµСЂ С‚РµР»РµС„РѕРЅСѓ.");
                return;
            }
            ClientRepository clientRepo = new ClientRepository();
            Client newClient = Client.builder()
                .firstName("РќРѕРІРёР№ РєР»С–С”РЅС‚")
                .lastName("-")
                .phoneNumber(phone)
                .build();
            clientRepo.save(newClient);
            // РЁСѓРєР°С”РјРѕ Р№РѕРіРѕ Р·РЅРѕРІСѓ С‰РѕР± РѕС‚СЂРёРјР°С‚Рё ID
            currentClient = clientRepo.findAll().stream()
                .filter(c -> phone.equals(c.getPhoneNumber()))
                .findFirst().orElse(null);
        }
        
        OrderRepository orderRepo = new OrderRepository();
        
        // РџРµСЂРµРІС–СЂРєР° РЅР° РЅР°СЏРІРЅС–СЃС‚СЊ СѓР¶Рµ С–СЃРЅСѓСЋС‡РѕС— Р·Р°СЏРІРєРё
        boolean hasPending = orderRepo.findAll().stream()
            .anyMatch(o -> o.getClientId() == currentClient.getId() && o.getStatus().equals("NEW") && o.getTotalPrice().compareTo(BigDecimal.ZERO) == 0);
            
        if (hasPending) {
            showAlert(Alert.AlertType.WARNING, "Р—Р°С‡РµРєР°Р№С‚Рµ", "РЈ РІР°СЃ РІР¶Рµ С” Р°РєС‚РёРІРЅР° Р·Р°СЏРІРєР° РЅР° РєРѕРЅСЃСѓР»СЊС‚Р°С†С–СЋ. Р‘СѓРґСЊ Р»Р°СЃРєР°, Р·Р°С‡РµРєР°Р№С‚Рµ РїРѕРєРё РјРё Р·РІ'СЏР¶РµРјРѕСЃСЏ Р· РІР°РјРё.");
            return;
        }

        Order consultation = Order.builder()
            .clientId(currentClient.getId())
            .orderDate(LocalDateTime.now())
            .status("NEW") // РЎС‚Р°С‚СѓСЃ РґР»СЏ Р°РґРјС–РЅС–СЃС‚СЂР°С‚РѕСЂР°
            .totalPrice(BigDecimal.ZERO)
            .notes("Р—Р°РїРёСЃ РЅР° РєРѕРЅСЃСѓР»СЊС‚Р°С†С–СЋ С‡РµСЂРµР· РїРѕСЂС‚Р°Р» РєР»С–С”РЅС‚Р°")
            .build();
            
        orderRepo.save(consultation);
        showAlert(Alert.AlertType.INFORMATION, "РЈСЃРїС–С…!", "Р’Р°С€Сѓ Р·Р°СЏРІРєСѓ РЅР° РєРѕРЅСЃСѓР»СЊС‚Р°С†С–СЋ РїСЂРёР№РЅСЏС‚Рѕ. РњРё Р·РІ'СЏР¶РµРјРѕСЃСЏ Р· РІР°РјРё РЅР°Р№Р±Р»РёР¶С‡РёРј С‡Р°СЃРѕРј.");
        loadClientOrders(currentClient.getId());
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void loadClientOrders(int clientId) {
        ordersContainer.getChildren().clear();
        OrderRepository orderRepo = new OrderRepository();
        List<Order> clientOrders = orderRepo.findAll().stream()
                .filter(o -> o.getClientId() == clientId)
                .toList();
                
        if (clientOrders.isEmpty()) {
            Label noOrdersLabel = new Label("РЈ РІР°СЃ РїРѕРєРё РЅРµРјР°С” Р°РєС‚РёРІРЅРёС… Р·Р°РјРѕРІР»РµРЅСЊ.");
            noOrdersLabel.setStyle("-fx-text-fill: -color-fg-muted;");
            ordersContainer.getChildren().add(noOrdersLabel);
            return;
        }
        
        java.util.Map<String, String> statusMap = new java.util.HashMap<>();
        statusMap.put("NEW", "РќРћР’РР™");
        statusMap.put("IN_PROGRESS", "Р’ РџР РћР¦Р•РЎР†");
        statusMap.put("FITTING", "РџР РРњР†Р РљРђ");
        statusMap.put("READY", "Р“РћРўРћР’Рћ");
        statusMap.put("DELIVERED", "Р’РР”РђРќРћ");
        
        for (Order order : clientOrders) {
            VBox orderBox = new VBox(10);
            orderBox.setStyle("-fx-background-color: -color-bg-subtle; -fx-background-radius: 8; -fx-padding: 15;");
            
            HBox headerBox = new HBox(10);
            headerBox.setAlignment(Pos.CENTER_LEFT);
            
            Label titleLabel = new Label("Р—Р°РјРѕРІР»РµРЅРЅСЏ в„–" + order.getId());
            titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: -color-fg-default;");
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            
            String localizedStatus = statusMap.getOrDefault(order.getStatus(), order.getStatus());
            Label statusLabel = new Label(localizedStatus);
            // РљРѕР»С–СЂ СЃС‚Р°С‚СѓСЃСѓ Р·Р°Р»РµР¶РёС‚СЊ РІС–Рґ С‚РµРєСЃС‚Сѓ
            if ("READY".equalsIgnoreCase(order.getStatus()) || "DELIVERED".equalsIgnoreCase(order.getStatus())) {
                statusLabel.setStyle("-fx-background-color: -color-success-emphasis; -fx-text-fill: white; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
            } else if ("IN_PROGRESS".equalsIgnoreCase(order.getStatus()) || "FITTING".equalsIgnoreCase(order.getStatus())) {
                statusLabel.setStyle("-fx-background-color: -color-warning-emphasis; -fx-text-fill: white; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
            } else {
                statusLabel.setStyle("-fx-background-color: -color-accent-emphasis; -fx-text-fill: white; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
            }
            
            headerBox.getChildren().addAll(titleLabel, spacer, statusLabel);
            
            Label dateLabel = new Label("Р”Р°С‚Р° РѕС„РѕСЂРјР»РµРЅРЅСЏ: " + (order.getOrderDate() != null ? order.getOrderDate().toString() : "РќРµРІС–РґРѕРјРѕ"));
            dateLabel.setStyle("-fx-text-fill: -color-fg-muted;");
            
            Label priceLabel = new Label("РЎСѓРјР°: " + order.getTotalPrice() + " РіСЂРЅ");
            priceLabel.setStyle("-fx-text-fill: -color-fg-default; -fx-font-weight: bold;");
            
            orderBox.getChildren().addAll(headerBox, dateLabel, priceLabel);
            ordersContainer.getChildren().add(orderBox);
        }
    }

    @FXML
    public void onLogout() {
        UserSession.setCurrentClient(null);
        SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Р’С…С–Рґ РІ СЃРёСЃС‚РµРјСѓ", 400, 600);
    }
    
    @FXML
    public void onToggleTheme() {
        SceneManager.toggleTheme();
    }
}
