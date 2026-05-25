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
        welcomeLabel.setText("Портал для клієнтів (без авторизації)");
        
        Label noOrdersLabel = new Label("Введіть ваш номер телефону вище та натисніть 'Знайти мої замовлення'.");
        noOrdersLabel.setStyle("-fx-text-fill: -color-fg-muted;");
        ordersContainer.getChildren().add(noOrdersLabel);
    }

    @FXML
    public void onSearchOrders() {
        String phone = phoneSearchField.getText();
        if (phone == null || phone.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Помилка", "Будь ласка, введіть номер телефону.");
            return;
        }

        ClientRepository clientRepo = new ClientRepository();
        currentClient = clientRepo.findAll().stream()
                .filter(c -> phone.equals(c.getPhoneNumber()))
                .findFirst().orElse(null);

        if (currentClient != null) {
            welcomeLabel.setText("Вітаємо, " + currentClient.getFirstName() + "!");
            loadClientOrders(currentClient.getId());
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Клієнта не знайдено", "Замовлень для такого номера телефону не знайдено.");
            ordersContainer.getChildren().clear();
        }
    }
    
    @FXML
    public void onBookConsultation() {
        if (currentClient == null) {
            // Створюємо тимчасового клієнта, якщо номера немає в базі
            String phone = phoneSearchField.getText();
            if (phone == null || phone.trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Помилка", "Щоб записатися на консультацію, введіть ваш номер телефону.");
                return;
            }
            ClientRepository clientRepo = new ClientRepository();
            Client newClient = Client.builder()
                .firstName("Новий клієнт")
                .lastName("-")
                .phoneNumber(phone)
                .build();
            clientRepo.save(newClient);
            // Шукаємо його знову щоб отримати ID
            currentClient = clientRepo.findAll().stream()
                .filter(c -> phone.equals(c.getPhoneNumber()))
                .findFirst().orElse(null);
        }
        
        OrderRepository orderRepo = new OrderRepository();
        
        // Перевірка на наявність уже існуючої заявки
        boolean hasPending = orderRepo.findAll().stream()
            .anyMatch(o -> o.getClientId() == currentClient.getId() && o.getStatus().equals("NEW") && o.getTotalPrice().compareTo(BigDecimal.ZERO) == 0);
            
        if (hasPending) {
            showAlert(Alert.AlertType.WARNING, "Зачекайте", "У вас вже є активна заявка на консультацію. Будь ласка, зачекайте поки ми зв'яжемося з вами.");
            return;
        }

        Order consultation = Order.builder()
            .clientId(currentClient.getId())
            .orderDate(LocalDateTime.now())
            .status("NEW") // Статус для адміністратора
            .totalPrice(BigDecimal.ZERO)
            .notes("Запис на консультацію через портал клієнта")
            .build();
            
        orderRepo.save(consultation);
        showAlert(Alert.AlertType.INFORMATION, "Успіх!", "Вашу заявку на консультацію прийнято. Ми зв'яжемося з вами найближчим часом.");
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
            Label noOrdersLabel = new Label("У вас поки немає активних замовлень.");
            noOrdersLabel.setStyle("-fx-text-fill: -color-fg-muted;");
            ordersContainer.getChildren().add(noOrdersLabel);
            return;
        }
        
        java.util.Map<String, String> statusMap = new java.util.HashMap<>();
        statusMap.put("NEW", "НОВИЙ");
        statusMap.put("IN_PROGRESS", "В ПРОЦЕСІ");
        statusMap.put("FITTING", "ПРИМІРКА");
        statusMap.put("READY", "ГОТОВО");
        statusMap.put("DELIVERED", "ВИДАНО");
        
        for (Order order : clientOrders) {
            VBox orderBox = new VBox(10);
            orderBox.setStyle("-fx-background-color: -color-bg-subtle; -fx-background-radius: 8; -fx-padding: 15;");
            
            HBox headerBox = new HBox(10);
            headerBox.setAlignment(Pos.CENTER_LEFT);
            
            Label titleLabel = new Label("Замовлення №" + order.getId());
            titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: -color-fg-default;");
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            
            String localizedStatus = statusMap.getOrDefault(order.getStatus(), order.getStatus());
            Label statusLabel = new Label(localizedStatus);
            // Колір статусу залежить від тексту
            if ("READY".equalsIgnoreCase(order.getStatus()) || "DELIVERED".equalsIgnoreCase(order.getStatus())) {
                statusLabel.setStyle("-fx-background-color: -color-success-emphasis; -fx-text-fill: white; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
            } else if ("IN_PROGRESS".equalsIgnoreCase(order.getStatus()) || "FITTING".equalsIgnoreCase(order.getStatus())) {
                statusLabel.setStyle("-fx-background-color: -color-warning-emphasis; -fx-text-fill: white; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
            } else {
                statusLabel.setStyle("-fx-background-color: -color-accent-emphasis; -fx-text-fill: white; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
            }
            
            headerBox.getChildren().addAll(titleLabel, spacer, statusLabel);
            
            Label dateLabel = new Label("Дата оформлення: " + (order.getOrderDate() != null ? order.getOrderDate().toString() : "Невідомо"));
            dateLabel.setStyle("-fx-text-fill: -color-fg-muted;");
            
            Label priceLabel = new Label("Сума: " + order.getTotalPrice() + " грн");
            priceLabel.setStyle("-fx-text-fill: -color-fg-default; -fx-font-weight: bold;");
            
            orderBox.getChildren().addAll(headerBox, dateLabel, priceLabel);
            ordersContainer.getChildren().add(orderBox);
        }
    }

    @FXML
    public void onLogout() {
        UserSession.setCurrentClient(null);
        SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Вхід в систему", 400, 600);
    }
    
    @FXML
    public void onToggleTheme() {
        SceneManager.toggleTheme();
    }
}
