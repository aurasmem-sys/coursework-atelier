package com.mysuperproject.atelier.view;

import com.mysuperproject.atelier.entity.Client;
import com.mysuperproject.atelier.entity.Material;
import com.mysuperproject.atelier.entity.MaterialUsage;
import com.mysuperproject.atelier.entity.MeasurementSet;
import com.mysuperproject.atelier.entity.Order;
import com.mysuperproject.atelier.entity.OrderItem;
import com.mysuperproject.atelier.entity.Service;
import com.mysuperproject.atelier.entity.User;
import com.mysuperproject.atelier.repository.ClientRepository;
import com.mysuperproject.atelier.repository.MaterialRepository;
import com.mysuperproject.atelier.repository.MaterialUsageRepository;
import com.mysuperproject.atelier.repository.MeasurementSetRepository;
import com.mysuperproject.atelier.repository.OrderItemRepository;
import com.mysuperproject.atelier.repository.OrderRepository;
import com.mysuperproject.atelier.repository.ServiceRepository;
import com.mysuperproject.atelier.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {

  @FXML
  private TabPane mainTabPane;

  // Клієнти
  @FXML
  private TableView<Client> clientsTable;
  @FXML
  private TableColumn<Client, Integer> clientIdCol;
  @FXML
  private TableColumn<Client, String> clientFirstNameCol;
  @FXML
  private TableColumn<Client, String> clientLastNameCol;
  @FXML
  private TableColumn<Client, String> clientPhoneCol;
  @FXML
  private TableColumn<Client, String> clientEmailCol;
  @FXML
  private TextField clientFirstNameField, clientLastNameField, clientPhoneField, clientEmailField;
  @FXML
  private TextField clientSearchField;

  // Мірки
  @FXML
  private TextField measHeightField, measChestField, measWaistField, measHipsField;
  @FXML
  private javafx.scene.control.TextArea measNotesArea;

  private MeasurementSetRepository measRepo = new MeasurementSetRepository();
  private MeasurementSet currentMeasSet;

  // Працівники
  @FXML
  private TableView<User> employeesTable;
  @FXML
  private TableColumn<User, Integer> empIdCol;
  @FXML
  private TableColumn<User, String> empFirstNameCol, empLastNameCol, emproleCol, empPhoneCol;
  @FXML
  private TextField empFirstNameField, empLastNameField, emproleField, empPhoneField;

  // Матеріали
  @FXML
  private TableView<Material> materialsTable;
  @FXML
  private TableColumn<Material, Integer> matIdCol;
  @FXML
  private TableColumn<Material, String> matNameCol, matUnitCol;
  @FXML
  private TableColumn<Material, BigDecimal> matPriceCol, matQtyCol;
  @FXML
  private TextField matNameField, matUnitField, matPriceField, matQtyField;

  @FXML
  private javafx.scene.control.Button btnReset2FA;
  @FXML
  private javafx.scene.control.Button btnExport;

  // Послуги
  @FXML
  private TableView<Service> servicesTable;
  @FXML
  private TableColumn<Service, Integer> srvIdCol;
  @FXML
  private TableColumn<Service, String> srvNameCol, srvDescCol;
  @FXML
  private TableColumn<Service, BigDecimal> srvPriceCol;
  @FXML
  private TextField srvNameField, srvPriceField;
  @FXML
  private javafx.scene.control.TextArea srvDescField;

  // Замовлення
  @FXML
  private TableView<Order> ordersTable;
  @FXML
  private TableColumn<Order, Integer> ordIdCol, ordClientCol, ordEmpCol;
  @FXML
  private TableColumn<Order, LocalDateTime> ordDateCol;
  @FXML
  private TableColumn<Order, String> ordStatusCol;
  @FXML
  private TableColumn<Order, BigDecimal> ordTotalCol;
  @FXML
  private ComboBox<Client> ordClientComboBox;
  @FXML
  private ComboBox<User> ordEmpComboBox;
  @FXML
  private ComboBox<Service> ordServiceComboBox;
  @FXML
  private Label ordTotalLabel;

  private OrderItemRepository ordItemRepo = new OrderItemRepository();
  private List<MaterialUsage> tempMaterialUsages = new ArrayList<>();

  @FXML
  private ComboBox<String> ordStatusComboBox;

  // Списання матеріалів
  @FXML
  private javafx.scene.control.ComboBox<Material> matUsageComboBox;
  @FXML
  private TextField matUsageQtyField;
  @FXML
  private javafx.scene.control.ListView<String> matUsageListView;

  private MaterialUsageRepository matUsageRepo = new MaterialUsageRepository();

  // Аналітика
  @FXML
  private PieChart ordersPieChart;

  private ClientRepository clientRepo = new ClientRepository();
  private UserRepository userRepo = new UserRepository();
  private MaterialRepository matRepo = new MaterialRepository();
  private ServiceRepository srvRepo = new ServiceRepository();
  private OrderRepository ordRepo = new OrderRepository();

  private ObservableList<Client> clientList = FXCollections.observableArrayList();
  private ObservableList<User> userList = FXCollections.observableArrayList();
  private ObservableList<Material> matList = FXCollections.observableArrayList();
  private ObservableList<Service> srvList = FXCollections.observableArrayList();
  private ObservableList<Order> ordList = FXCollections.observableArrayList();

  @FXML
  public void initialize() {
    applyRoleRestrictions();
    initClients();
    initEmployees();
    initMaterials();
    initServices();
    initOrders();
    onRefreshAnalytics();
  }

  @FXML
  public void onRefreshAnalytics() {
    if (ordersPieChart == null) {
      return;
    }
    try {
      java.util.Map<String, Long> statusCounts = ordRepo.findAll().stream()
          .collect(Collectors.groupingBy(o -> o.getStatus() == null ? "НЕВІДОМО" : o.getStatus(),
              Collectors.counting()));

      java.util.Map<String, String> statusMap = new java.util.HashMap<>();
      statusMap.put("NEW", "НОВИЙ");
      statusMap.put("IN_PROGRESS", "В ПРОЦЕСІ");
      statusMap.put("FITTING", "ПРИМІРКА");
      statusMap.put("READY", "ГОТОВО");
      statusMap.put("DELIVERED", "ВИДАНО");

      ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
      for (java.util.Map.Entry<String, Long> entry : statusCounts.entrySet()) {
        String localized = statusMap.getOrDefault(entry.getKey(), entry.getKey());
        pieChartData.add(
            new PieChart.Data(localized + " (" + entry.getValue() + ")", entry.getValue()));
      }
      ordersPieChart.setData(pieChartData);
    } catch (Exception e) {
      System.err.println("Помилка оновлення аналітики: " + e.getMessage());
    }
  }

  private void applyRoleRestrictions() {
    User currentUser = com.mysuperproject.atelier.util.UserSession.getCurrentUser();
    if (currentUser != null && mainTabPane != null) {
      String role = currentUser.getRole();
      if (!"ADMIN".equals(role)) {
        if (btnReset2FA != null) {
          btnReset2FA.setVisible(false);
        }
        if (btnExport != null) {
          btnExport.setVisible(false);
        }
      }
      if ("MASTER".equals(role)) {
        mainTabPane.getTabs().removeIf(t -> !t.getText().equals("Замовлення"));
      } else if ("RECEPTIONIST".equals(role)) {
        mainTabPane.getTabs().removeIf(
            t -> t.getText().equals("Працівники") || t.getText().equals("Послуги") || t.getText()
                .equals("Аналітика"));
      }
    }
  }

  private void initClients() {
    clientIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
    clientFirstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
    clientLastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
    clientPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
    clientEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

    refreshClients();

    clientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
      if (newSel != null) {
        clientFirstNameField.setText(newSel.getFirstName());
        clientLastNameField.setText(newSel.getLastName());
        clientPhoneField.setText(newSel.getPhoneNumber());
        clientEmailField.setText(newSel.getEmail());
        loadMeasurements(newSel.getId());
      }
    });

    // Додаємо лісенер для пошуку
    if (clientSearchField != null) {
      clientSearchField.textProperty().addListener((obs, oldVal, newVal) -> {
        filterClients(newVal);
      });
    }
  }

  private void refreshClients() {
    clientList.setAll(clientRepo.findAll());
    clientsTable.setItems(clientList);
  }

  private void filterClients(String query) {
    // Якщо поле пошуку пусте - показуємо всіх
    if (query == null || query.trim().isEmpty()) {
      refreshClients();
      return;
    }
    String lowerCaseQuery = query.toLowerCase();

    // Шукаємо по імені або прізвищу (без урахування регістру)
    List<Client> filtered = clientRepo.findAll().stream()
        .filter(c -> c.getFirstName().toLowerCase().contains(lowerCaseQuery) ||
            c.getLastName().toLowerCase().contains(lowerCaseQuery))
        .toList();
    clientList.setAll(filtered);
  }

  private void loadMeasurements(int clientId) {
    currentMeasSet = measRepo.findByClientId(clientId).orElse(null);
    if (currentMeasSet != null) {
      measHeightField.setText(
          currentMeasSet.getHeight() != null ? currentMeasSet.getHeight().toString() : "");
      measChestField.setText(
          currentMeasSet.getChest() != null ? currentMeasSet.getChest().toString() : "");
      measWaistField.setText(
          currentMeasSet.getWaist() != null ? currentMeasSet.getWaist().toString() : "");
      measHipsField.setText(
          currentMeasSet.getHips() != null ? currentMeasSet.getHips().toString() : "");
      measNotesArea.setText(currentMeasSet.getNotes() != null ? currentMeasSet.getNotes() : "");
    } else {
      measHeightField.clear();
      measChestField.clear();
      measWaistField.clear();
      measHipsField.clear();
      measNotesArea.clear();
    }
  }

  private void showError(String msg) {
    Alert a = new Alert(Alert.AlertType.ERROR);
    a.setTitle("Помилка валідації");
    a.setHeaderText(null);
    a.setContentText(msg);
    a.show();
  }

  private boolean validateClientData(String fName, String lName, String phone, String email) {
    if (fName == null || !fName.matches("^[A-Za-zА-Яа-яІіЇїЄєҐґ\\s\\-']{2,}$")) {
      showError("Ім'я повинно містити лише літери та бути не коротшим за 2 символи!");
      return false;
    }
    if (lName == null || !lName.matches("^[A-Za-zА-Яа-яІіЇїЄєҐґ\\s\\-']{2,}$")) {
      showError("Прізвище повинно містити лише літери та бути не коротшим за 2 символи!");
      return false;
    }
    if (phone == null || !phone.matches("^\\+?\\d{10,15}$")) {
      showError("Невірний формат телефону! Очікується від 10 до 15 цифр.");
      return false;
    }
    if (email != null && !email.isEmpty() && !email.matches(
        "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
      showError("Невірний формат email! (приклад: name@gmail.com)");
      return false;
    }
    return true;
  }

  @FXML
  public void onSaveMeasurements() {
    Client c = clientsTable.getSelectionModel().getSelectedItem();
    if (c == null) {
      Alert a = new Alert(Alert.AlertType.WARNING, "Виберіть клієнта з таблиці");
      a.show();
      return;
    }

    try {
      if (measHeightField.getText().isEmpty()) {
        throw new IllegalArgumentException(
            "Поле 'Зріст' є обов'язковим! Будь ласка, введіть зріст клієнта.");
      }
      BigDecimal h = new BigDecimal(measHeightField.getText());
      BigDecimal ch =
          measChestField.getText().isEmpty() ? null : new BigDecimal(measChestField.getText());
      BigDecimal w =
          measWaistField.getText().isEmpty() ? null : new BigDecimal(measWaistField.getText());
      BigDecimal hi =
          measHipsField.getText().isEmpty() ? null : new BigDecimal(measHipsField.getText());

      if (currentMeasSet != null) {
        currentMeasSet.setHeight(h);
        currentMeasSet.setChest(ch);
        currentMeasSet.setWaist(w);
        currentMeasSet.setHips(hi);
        currentMeasSet.setNotes(measNotesArea.getText());
        measRepo.update(currentMeasSet);
      } else {
        currentMeasSet = MeasurementSet.builder()
            .clientId(c.getId())
            .height(h)
            .chest(ch)
            .waist(w)
            .hips(hi)
            .notes(measNotesArea.getText())
            .build();
        measRepo.save(currentMeasSet);
      }
      Alert a = new Alert(Alert.AlertType.INFORMATION, "Мірки успішно збережено!");
      a.setHeaderText(null);
      a.show();
    } catch (Exception e) {
      Alert a = new Alert(Alert.AlertType.ERROR, "Помилка вводу: перевірте числа");
      a.show();
    }
  }

  @FXML
  public void onClientAdd() {
    String fName = clientFirstNameField.getText();
    String lName = clientLastNameField.getText();
    String phone = clientPhoneField.getText();
    String email = clientEmailField.getText();

    if (!validateClientData(fName, lName, phone, email)) {
      return;
    }

    if (clientList.stream().anyMatch(c -> c.getPhoneNumber().equals(phone))) {
      showError("Клієнт з таким номером телефону вже існує! Використовуйте кнопку 'Оновити'.");
      return;
    }

    Client c = Client.builder().firstName(fName)
        .lastName(lName)
        .phoneNumber(phone).email(email).build();
    clientRepo.save(c);
    refreshClients();
    clearClientFields();
  }

  @FXML
  public void onClientUpdate() {
    Client c = clientsTable.getSelectionModel().getSelectedItem();
    if (c != null) {
      String fName = clientFirstNameField.getText();
      String lName = clientLastNameField.getText();
      String phone = clientPhoneField.getText();
      String email = clientEmailField.getText();

      if (!validateClientData(fName, lName, phone, email)) {
        return;
      }

      c.setFirstName(fName);
      c.setLastName(lName);
      c.setPhoneNumber(phone);
      c.setEmail(email);
      clientRepo.update(c);
      refreshClients();
    } else {
      showError("Оберіть клієнта з таблиці!");
    }
  }

  @FXML
  public void onClientDelete() {
    Client c = clientsTable.getSelectionModel().getSelectedItem();
    if (c != null) {
      clientRepo.delete(c.getId());
      refreshClients();
      clearClientFields();
    }
  }

  private void clearClientFields() {
    clientFirstNameField.clear();
    clientLastNameField.clear();
    clientPhoneField.clear();
    clientEmailField.clear();
  }


  private void initEmployees() {
    empIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
    empFirstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
    empLastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
    emproleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
    empPhoneCol.setCellValueFactory(new PropertyValueFactory<>("email"));
    refreshEmployees();
    employeesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
      if (newSel != null) {
        empFirstNameField.setText(newSel.getFirstName());
        empLastNameField.setText(newSel.getLastName());
        emproleField.setText(newSel.getRole());
        empPhoneField.setText(newSel.getEmail());
      }
    });
  }

  private void refreshEmployees() {
    userList.setAll(userRepo.findAll());
    employeesTable.setItems(userList);
  }

  private boolean validateEmpData(String fName, String lName, String role, String email) {
    if (fName == null || !fName.matches("^[A-Za-zА-Яа-яІіЇїЄєҐґ\\s\\-']{2,}$")) {
      showError("Ім'я повинно містити лише літери та бути не коротшим за 2 символи!");
      return false;
    }
    if (lName == null || !lName.matches("^[A-Za-zА-Яа-яІіЇїЄєҐґ\\s\\-']{2,}$")) {
      showError("Прізвище повинно містити лише літери та бути не коротшим за 2 символи!");
      return false;
    }
    if (role == null || !(role.equals("ADMIN") || role.equals("MASTER") || role.equals(
        "RECEPTIONIST"))) {
      showError("Посада повинна бути однією з: ADMIN, MASTER, RECEPTIONIST!");
      return false;
    }
    if (email == null || !email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
      showError("Невірний формат email!");
      return false;
    }
    return true;
  }

  @FXML
  public void onEmpAdd() {
    String fName = empFirstNameField.getText();
    String lName = empLastNameField.getText();
    String role = emproleField.getText();
    String email = empPhoneField.getText(); // note: using email field mapped from empPhoneField for historic reasons

    if (!validateEmpData(fName, lName, role, email)) {
      return;
    }

    if (userList.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email))) {
      showError("Працівник з таким email вже існує! Використовуйте кнопку 'Оновити'.");
      return;
    }

    User e = User.builder().firstName(fName)
        .lastName(lName)
        .role(role).email(email).build();
    userRepo.save(e);
    refreshEmployees();
    clearEmpFields();
  }

  @FXML
  public void onEmpUpdate() {
    User e = employeesTable.getSelectionModel().getSelectedItem();
    if (e != null) {
      String fName = empFirstNameField.getText();
      String lName = empLastNameField.getText();
      String role = emproleField.getText();
      String email = empPhoneField.getText();

      if (!validateEmpData(fName, lName, role, email)) {
        return;
      }

      e.setFirstName(fName);
      e.setLastName(lName);
      e.setRole(role);
      e.setEmail(email);
      userRepo.update(e);
      refreshEmployees();
    } else {
      showError("Оберіть співробітника з таблиці!");
    }
  }

  @FXML
  public void onEmpDelete() {
    User e = employeesTable.getSelectionModel().getSelectedItem();
    if (e != null) {
      userRepo.delete(e.getId());
      refreshEmployees();
      clearEmpFields();
    }
  }

  private void clearEmpFields() {
    empFirstNameField.clear();
    empLastNameField.clear();
    emproleField.clear();
    empPhoneField.clear();
  }


  private void initMaterials() {
    matIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
    matNameCol.setCellValueFactory(new PropertyValueFactory<>("materialName"));
    matUnitCol.setCellValueFactory(new PropertyValueFactory<>("unit"));
    matPriceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerUnit"));
    matQtyCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
    refreshMaterials();
    materialsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, n) -> {
      if (n != null) {
        matNameField.setText(n.getMaterialName());
        matUnitField.setText(n.getUnit());
        matPriceField.setText(n.getPricePerUnit() != null ? n.getPricePerUnit().toString() : "");
        matQtyField.setText(n.getStockQuantity() != null ? n.getStockQuantity().toString() : "0");
      }
    });
  }

  private void refreshMaterials() {
    matList.setAll(matRepo.findAll());
    materialsTable.setItems(matList);
  }

  @FXML
  public void onMatAdd() {
    try {
      if (matNameField.getText().isEmpty() || matUnitField.getText().isEmpty()
          || matPriceField.getText().isEmpty() || matQtyField.getText().isEmpty()) {
        throw new IllegalArgumentException("Заповніть всі поля для матеріалу!");
      }
      String matName = matNameField.getText();
      if (matList.stream().anyMatch(m -> m.getMaterialName().equalsIgnoreCase(matName))) {
        throw new IllegalArgumentException(
            "Матеріал з такою назвою вже існує! Використовуйте кнопку 'Оновити'.");
      }
      BigDecimal price = new BigDecimal(matPriceField.getText());
      BigDecimal qty = new BigDecimal(matQtyField.getText());
      if (price.compareTo(BigDecimal.ZERO) < 0 || qty.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Ціна та кількість не можуть бути від'ємними!");
      }
      Material m = Material.builder().materialName(matNameField.getText())
          .unit(matUnitField.getText())
          .pricePerUnit(price)
          .stockQuantity(qty)
          .build();
      matRepo.save(m);
      refreshMaterials();
      clearMatFields();
    } catch (NumberFormatException e) {
      showError("Ціна та кількість мають бути числами (наприклад, 150.50)");
    } catch (Exception e) {
      showError(e.getMessage());
    }
  }

  @FXML
  public void onMatUpdate() {
    Material m = materialsTable.getSelectionModel().getSelectedItem();
    if (m != null) {
      try {
        if (matNameField.getText().isEmpty() || matUnitField.getText().isEmpty()
            || matPriceField.getText().isEmpty() || matQtyField.getText().isEmpty()) {
          throw new IllegalArgumentException("Заповніть всі поля для матеріалу!");
        }
        BigDecimal price = new BigDecimal(matPriceField.getText());
        BigDecimal qty = new BigDecimal(matQtyField.getText());
        if (price.compareTo(BigDecimal.ZERO) < 0 || qty.compareTo(BigDecimal.ZERO) < 0) {
          throw new IllegalArgumentException("Ціна та кількість не можуть бути від'ємними!");
        }
        m.setMaterialName(matNameField.getText());
        m.setUnit(matUnitField.getText());
        m.setPricePerUnit(price);
        m.setStockQuantity(qty);
        matRepo.update(m);
        refreshMaterials();
      } catch (NumberFormatException e) {
        showError("Ціна та кількість мають бути числами.");
      } catch (Exception e) {
        showError(e.getMessage());
      }
    } else {
      showError("Виберіть матеріал з таблиці!");
    }
  }

  @FXML
  public void onMatDelete() {
    Material m = materialsTable.getSelectionModel().getSelectedItem();
    if (m != null) {
      matRepo.delete(m.getId());
      refreshMaterials();
      clearMatFields();
    }
  }

  private void clearMatFields() {
    matNameField.clear();
    matUnitField.clear();
    matPriceField.clear();
    matQtyField.clear();
  }

  private void initServices() {
    srvIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
    srvNameCol.setCellValueFactory(new PropertyValueFactory<>("serviceName"));
    srvDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
    srvPriceCol.setCellValueFactory(new PropertyValueFactory<>("basePrice"));
    refreshServices();
    servicesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, n) -> {
      if (n != null) {
        srvNameField.setText(n.getServiceName());
        srvDescField.setText(n.getDescription());
        srvPriceField.setText(n.getBasePrice().toString());
      }
    });
  }

  private void refreshServices() {
    srvList.setAll(srvRepo.findAll());
    servicesTable.setItems(srvList);
  }

  @FXML
  public void onSrvAdd() {
    try {
      if (srvNameField.getText().isEmpty() || srvPriceField.getText().isEmpty()) {
        throw new IllegalArgumentException("Заповніть назву та ціну послуги!");
      }
      String sName = srvNameField.getText();
      if (srvList.stream().anyMatch(s -> s.getServiceName().equalsIgnoreCase(sName))) {
        throw new IllegalArgumentException(
            "Послуга з такою назвою вже існує! Використовуйте кнопку 'Оновити'.");
      }
      BigDecimal price = new BigDecimal(srvPriceField.getText());
      if (price.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Ціна не може бути від'ємною!");
      }

      Service s = Service.builder().serviceName(sName)
          .description(srvDescField.getText())
          .basePrice(price).build();
      srvRepo.save(s);
      refreshServices();
      clearSrvFields();
    } catch (NumberFormatException e) {
      showError("Ціна має бути числом!");
    } catch (Exception e) {
      showError(e.getMessage());
    }
  }

  @FXML
  public void onSrvUpdate() {
    Service s = servicesTable.getSelectionModel().getSelectedItem();
    if (s != null) {
      try {
        if (srvNameField.getText().isEmpty() || srvPriceField.getText().isEmpty()) {
          throw new IllegalArgumentException("Заповніть назву та ціну послуги!");
        }
        BigDecimal price = new BigDecimal(srvPriceField.getText());
        if (price.compareTo(BigDecimal.ZERO) < 0) {
          throw new IllegalArgumentException("Ціна не може бути від'ємною!");
        }

        s.setServiceName(srvNameField.getText());
        s.setDescription(srvDescField.getText());
        s.setBasePrice(price);
        srvRepo.update(s);
        refreshServices();
      } catch (NumberFormatException e) {
        showError("Ціна має бути числом!");
      } catch (Exception e) {
        showError(e.getMessage());
      }
    } else {
      showError("Виберіть послугу з таблиці!");
    }
  }

  @FXML
  public void onSrvDelete() {
    Service s = servicesTable.getSelectionModel().getSelectedItem();
    if (s != null) {
      srvRepo.delete(s.getId());
      refreshServices();
      clearSrvFields();
    }
  }

  private void clearSrvFields() {
    srvNameField.clear();
    srvDescField.clear();
    srvPriceField.clear();
  }

  private void initOrders() {
    ordIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
    ordClientCol.setCellValueFactory(new PropertyValueFactory<>("clientId"));
    ordEmpCol.setCellValueFactory(new PropertyValueFactory<>("assignedMasterId"));
    ordDateCol.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
    ordStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
    ordTotalCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
    refreshOrders();

    ordClientComboBox.setItems(clientList);
    ordClientComboBox.setConverter(new javafx.util.StringConverter<Client>() {
      @Override
      public String toString(Client c) {
        return c == null ? "" : c.getFirstName() + " " + c.getLastName();
      }

      @Override
      public Client fromString(String s) {
        return null;
      }
    });

    ordServiceComboBox.setItems(srvList);
    ordServiceComboBox.setConverter(new javafx.util.StringConverter<Service>() {
      @Override
      public String toString(Service s) {
        return s == null ? "" : s.getServiceName() + " (" + s.getBasePrice() + " грн)";
      }

      @Override
      public Service fromString(String s) {
        return null;
      }
    });

    ordEmpComboBox.setItems(userList);
    ordEmpComboBox.setConverter(new javafx.util.StringConverter<User>() {
      @Override
      public String toString(User u) {
        return u == null ? "" : u.getFirstName() + " " + u.getLastName();
      }

      @Override
      public User fromString(String string) {
        return null;
      }
    });

    java.util.Map<String, String> statusMap = new java.util.HashMap<>();
    statusMap.put("NEW", "НОВИЙ");
    statusMap.put("IN_PROGRESS", "В ПРОЦЕСІ");
    statusMap.put("FITTING", "ПРИМІРКА");
    statusMap.put("READY", "ГОТОВО");
    statusMap.put("DELIVERED", "ВИДАНО");

    ordStatusComboBox.setItems(
        FXCollections.observableArrayList("NEW", "IN_PROGRESS", "FITTING", "READY", "DELIVERED"));
    ordStatusComboBox.setConverter(new javafx.util.StringConverter<String>() {
      @Override
      public String toString(String key) {
        return key == null ? "" : statusMap.getOrDefault(key, key);
      }

      @Override
      public String fromString(String string) {
        return string;
      }
    });

    ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, n) -> {
      if (n != null) {
        ordClientComboBox.setValue(
            clientList.stream().filter(c -> c.getId().equals(n.getClientId())).findFirst()
                .orElse(null));
        ordEmpComboBox.setValue(
            userList.stream().filter(u -> u.getId().equals(n.getAssignedMasterId())).findFirst()
                .orElse(null));
        ordStatusComboBox.setValue(n.getStatus());

        List<OrderItem> items = ordItemRepo.findByOrderId(n.getId());
        if (!items.isEmpty()) {
          OrderItem firstItem = items.get(0);
          Service srv = srvList.stream().filter(s -> s.getId().equals(firstItem.getServiceId()))
              .findFirst().orElse(null);
          ordServiceComboBox.setValue(srv);
        } else {
          ordServiceComboBox.setValue(null);
        }

        loadMaterialUsages(n.getId());
        calculateOrderTotal();
      }
    });

    // Заповнення ComboBox матеріалами
    matUsageComboBox.setItems(matList);
  }

  private void renderMatUsageListView() {
    matUsageListView.getItems().clear();
    for (MaterialUsage u : tempMaterialUsages) {
      Material m = matList.stream().filter(mat -> mat.getId().equals(u.getMaterialId())).findFirst()
          .orElse(null);
      if (m != null) {
        matUsageListView.getItems()
            .add(m.getMaterialName() + " - " + u.getQuantityUsed() + " " + m.getUnit());
      }
    }
  }

  private void loadMaterialUsages(int orderId) {
    tempMaterialUsages.clear();
    tempMaterialUsages.addAll(matUsageRepo.findByOrderId(orderId));
    renderMatUsageListView();
  }

  @FXML
  public void calculateOrderTotal() {
    BigDecimal total = BigDecimal.ZERO;
    Service s = ordServiceComboBox.getValue();
    if (s != null) {
      total = total.add(s.getBasePrice());
    }
    for (MaterialUsage u : tempMaterialUsages) {
      Material m = matList.stream().filter(mat -> mat.getId().equals(u.getMaterialId())).findFirst()
          .orElse(null);
      if (m != null) {
        BigDecimal matCost = m.getPricePerUnit().multiply(u.getQuantityUsed());
        total = total.add(matCost);
      }
    }
    ordTotalLabel.setText("Сума: " + total.toString() + " грн");
  }

  @FXML
  public void onAddTempMaterialUsage() {
    Material m = matUsageComboBox.getSelectionModel().getSelectedItem();
    if (m == null) {
      showError("Виберіть матеріал");
      return;
    }
    try {
      BigDecimal qty = new BigDecimal(matUsageQtyField.getText());
      if (qty.compareTo(BigDecimal.ZERO) <= 0) {
        showError("Кількість повинна бути більше нуля!");
        return;
      }
      if (m.getStockQuantity().compareTo(qty) < 0) {
        showError("Недостатньо матеріалу на складі! Залишок: " + m.getStockQuantity());
        return;
      }

      MaterialUsage mu = MaterialUsage.builder()
          .materialId(m.getId())
          .quantityUsed(qty)
          .build();

      tempMaterialUsages.add(mu);

      // Віднімаємо від складу тимчасово в пам'яті програми (фіксується в БД при збереженні замовлення)
      m.setStockQuantity(m.getStockQuantity().subtract(qty));
      matRepo.update(m);
      refreshMaterials();

      renderMatUsageListView();
      calculateOrderTotal();
      matUsageQtyField.clear();
    } catch (Exception e) {
      showError("Некоректна кількість");
    }
  }

  @FXML
  public void onRemoveTempMaterialUsage() {
    int idx = matUsageListView.getSelectionModel().getSelectedIndex();
    if (idx >= 0 && idx < tempMaterialUsages.size()) {
      MaterialUsage mu = tempMaterialUsages.remove(idx);

      // Повертаємо на склад
      Material m = matList.stream().filter(mat -> mat.getId().equals(mu.getMaterialId()))
          .findFirst().orElse(null);
      if (m != null) {
        m.setStockQuantity(m.getStockQuantity().add(mu.getQuantityUsed()));
        matRepo.update(m);
        refreshMaterials();
      }
      renderMatUsageListView();
      calculateOrderTotal();
    } else {
      showError("Виберіть матеріал зі списку для видалення!");
    }
  }

  private void refreshOrders() {
    ordList.setAll(ordRepo.findAll());
    ordersTable.setItems(ordList);
    onRefreshAnalytics();
  }

  @FXML
  public void onOrdAdd() {
    try {
      if (ordClientComboBox.getValue() == null || ordEmpComboBox.getValue() == null
          || ordServiceComboBox.getValue() == null) {
        throw new IllegalArgumentException("Будь ласка, оберіть клієнта, майстра та послугу!");
      }

      int clientId = ordClientComboBox.getValue().getId();
      int masterId = ordEmpComboBox.getValue().getId();
      String status = ordStatusComboBox.getValue() != null ? ordStatusComboBox.getValue() : "NEW";

      BigDecimal price = new BigDecimal(ordTotalLabel.getText().replaceAll("[^0-9.]", ""));

      boolean isDuplicate = ordRepo.findAll().stream().anyMatch(o ->
          o.getClientId() == clientId &&
              o.getAssignedMasterId() == masterId &&
              o.getStatus().equals(status) &&
              o.getTotalPrice().compareTo(price) == 0
      );

      if (isDuplicate) {
        throw new IllegalArgumentException(
            "Таке замовлення вже існує! Якщо ви хочете змінити його дані, скористайтесь кнопкою 'Оновити'.");
      }

      Order o = Order.builder().clientId(clientId)
          .assignedMasterId(masterId).orderDate(java.time.LocalDateTime.now())
          .status(status).totalPrice(price)
          .build();

      // Зберігаємо замовлення
      o = ordRepo.save(o);

      // Зберігаємо послугу
      ordItemRepo.save(OrderItem.builder()
          .orderId(o.getId())
          .serviceId(ordServiceComboBox.getValue().getId())
          .quantity(1)
          .price(ordServiceComboBox.getValue().getBasePrice())
          .build());

      // Зберігаємо матеріали
      for (MaterialUsage mu : tempMaterialUsages) {
        mu.setOrderId(o.getId());
        matUsageRepo.save(mu);
      }

      refreshOrders();
      clearOrdFields();
      new Alert(Alert.AlertType.INFORMATION, "Замовлення успішно створено!").show();
    } catch (Exception e) {
      showError(e.getMessage());
    }
  }

  @FXML
  public void onOrdUpdate() {
    Order o = ordersTable.getSelectionModel().getSelectedItem();
    if (o != null) {
      try {
        if (ordClientComboBox.getValue() == null || ordEmpComboBox.getValue() == null
            || ordServiceComboBox.getValue() == null) {
          throw new IllegalArgumentException("Будь ласка, оберіть клієнта, майстра та послугу!");
        }
        String newStatus =
            ordStatusComboBox.getValue() != null ? ordStatusComboBox.getValue() : o.getStatus();
        if (!"NEW".equals(newStatus)) {
          if (tempMaterialUsages.isEmpty()) {
            throw new IllegalArgumentException(
                "Щоб перевести замовлення в роботу (статус '" + newStatus
                    + "'), потрібно обов'язково списати хоча б один матеріал!");
          }
        }

        o.setClientId(ordClientComboBox.getValue().getId());
        o.setAssignedMasterId(ordEmpComboBox.getValue().getId());
        o.setStatus(newStatus);

        BigDecimal price = new BigDecimal(ordTotalLabel.getText().replaceAll("[^0-9.]", ""));
        o.setTotalPrice(price);

        ordRepo.update(o);

        // Оновлюємо послугу
        ordItemRepo.deleteByOrderId(o.getId());
        ordItemRepo.save(OrderItem.builder()
            .orderId(o.getId())
            .serviceId(ordServiceComboBox.getValue().getId())
            .quantity(1)
            .price(ordServiceComboBox.getValue().getBasePrice())
            .build());

        // Оновлюємо матеріали (ті що вже є, ми не повертали на склад у БД, тому спочатку повернемо існуючі, а потім збережемо нові)
        matUsageRepo.deleteByOrderId(o.getId());
        
        for (MaterialUsage mu : tempMaterialUsages) {
          mu.setOrderId(o.getId());
          matUsageRepo.save(mu);
        }

        refreshOrders();
        new Alert(Alert.AlertType.INFORMATION, "Замовлення успішно оновлено!").show();
      } catch (Exception e) {
        showError(e.getMessage());
      }
    } else {
      showError("Спочатку виберіть замовлення з таблиці!");
    }
  }

  @FXML
  public void onOrdDelete() {
    Order o = ordersTable.getSelectionModel().getSelectedItem();
    if (o != null) {
      // Повертаємо матеріали на склад
      List<MaterialUsage> usages = matUsageRepo.findByOrderId(o.getId());
      for (MaterialUsage mu : usages) {
        Material m = matList.stream().filter(mat -> mat.getId().equals(mu.getMaterialId()))
            .findFirst().orElse(null);
        if (m != null) {
          m.setStockQuantity(m.getStockQuantity().add(mu.getQuantityUsed()));
          matRepo.update(m);
        }
      }
      refreshMaterials();
      ordItemRepo.deleteByOrderId(o.getId());
      ordRepo.delete(o.getId());
      refreshOrders();
      clearOrdFields();
    }
  }

  @FXML
  private void clearOrdFields() {
    ordClientComboBox.setValue(null);
    ordEmpComboBox.setValue(null);
    ordServiceComboBox.setValue(null);
    ordStatusComboBox.setValue(null);
    tempMaterialUsages.clear();
    renderMatUsageListView();
    calculateOrderTotal();
  }

  @FXML
  public void onExportData() {
    java.util.List<String> choices = java.util.Arrays.asList("Клієнти", "Співробітники",
        "Матеріали", "Послуги", "Замовлення");
    javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>(
        "Клієнти", choices);
    dialog.setTitle("Експорт в Excel");
    dialog.setHeaderText("Виберіть, які дані ви хочете експортувати:");
    dialog.setContentText("Таблиця:");

    java.util.Optional<String> result = dialog.showAndWait();
    result.ifPresent(choice -> {
      try {
        String fileName = "atelier_export.csv";
        java.io.File file = new java.io.File(
            System.getProperty("user.home") + "/Desktop/" + fileName);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(file,
            java.nio.charset.StandardCharsets.UTF_8)) {
          writer.write('\ufeff'); // BOM for Excel

          if (choice.equals("Клієнти")) {
            writer.println("ID;Ім'я;Прізвище;Телефон;Email");
            for (com.mysuperproject.atelier.entity.Client c : clientList) {
              writer.printf("%d;%s;%s;\t%s;%s%n", c.getId(), c.getFirstName(), c.getLastName(),
                  c.getPhoneNumber(), c.getEmail() != null ? c.getEmail() : "");
            }
          } else if (choice.equals("Співробітники")) {
            writer.println("ID;Ім'я;Прізвище;Посада;Email");
            for (com.mysuperproject.atelier.entity.User e : userList) {
              writer.printf("%d;%s;%s;%s;\t%s%n", e.getId(), e.getFirstName(), e.getLastName(),
                  e.getRole(), e.getEmail());
            }
          } else if (choice.equals("Матеріали")) {
            writer.println("ID;Назва матеріалу;Одиниця виміру;Ціна за одиницю");
            for (com.mysuperproject.atelier.entity.Material m : matList) {
              writer.printf("%d;%s;%s;%s%n", m.getId(), m.getMaterialName(), m.getUnit(),
                  m.getPricePerUnit().toString());
            }
          } else if (choice.equals("Послуги")) {
            writer.println("ID;Назва послуги;Опис;Базова ціна");
            for (com.mysuperproject.atelier.entity.Service s : srvList) {
              writer.printf("%d;%s;%s;%s%n", s.getId(), s.getServiceName(), s.getDescription(),
                  s.getBasePrice().toString());
            }
          } else if (choice.equals("Замовлення")) {
            writer.println("ID;ID Клієнта;ID Співробітника;Дата;Статус;Загальна ціна");
            for (com.mysuperproject.atelier.entity.Order o : ordList) {
              writer.printf("%d;%d;%d;%s;%s;%s%n", o.getId(), o.getClientId(),
                  o.getAssignedMasterId(), o.getOrderDate().toString(), o.getStatus(),
                  o.getTotalPrice() != null ? o.getTotalPrice().toString() : "0");
            }
          }
        }
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Експорт успішний");
        alert.setHeaderText(null);
        alert.setContentText(
            "Дані (" + choice + ") успішно експортовано на Робочий стіл у файл " + fileName);
        alert.showAndWait();
      } catch (Exception e) {
        e.printStackTrace();
      }
    });
  }

  @FXML
  public void onLogout() {
    SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Вхід в систему",
        400, 600);
  }

  @FXML
  public void onReset2FA() {
    java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(
        LoginController.class);
    prefs.putBoolean("admin_2fa_setup_done", false);

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("2FA Скинуто");
    alert.setHeaderText(null);
    alert.setContentText(
        "Налаштування 2FA для адміністратора скинуто.\nВас буде виведено з системи. При наступному вході вам буде показано секретний ключ для підключення нового пристрою (телефону).");
    alert.showAndWait();

    onLogout();
  }

  @FXML
  public void onToggleTheme() {
    SceneManager.toggleTheme();
  }
}
