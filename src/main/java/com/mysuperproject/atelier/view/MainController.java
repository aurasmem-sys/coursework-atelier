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

  // РљР»С–С”РЅС‚Рё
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

  // РњС–СЂРєРё
  @FXML
  private TextField measHeightField, measChestField, measWaistField, measHipsField;
  @FXML
  private javafx.scene.control.TextArea measNotesArea;

  private MeasurementSetRepository measRepo = new MeasurementSetRepository();
  private MeasurementSet currentMeasSet;

  // РџСЂР°С†С–РІРЅРёРєРё
  @FXML
  private TableView<User> employeesTable;
  @FXML
  private TableColumn<User, Integer> empIdCol;
  @FXML
  private TableColumn<User, String> empFirstNameCol, empLastNameCol, emproleCol, empPhoneCol;
  @FXML
  private TextField empFirstNameField, empLastNameField, emproleField, empPhoneField;

  // РњР°С‚РµСЂС–Р°Р»Рё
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

  // РџРѕСЃР»СѓРіРё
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

  // Р—Р°РјРѕРІР»РµРЅРЅСЏ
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

  // РЎРїРёСЃР°РЅРЅСЏ РјР°С‚РµСЂС–Р°Р»С–РІ
  @FXML
  private javafx.scene.control.ComboBox<Material> matUsageComboBox;
  @FXML
  private TextField matUsageQtyField;
  @FXML
  private javafx.scene.control.ListView<String> matUsageListView;

  private MaterialUsageRepository matUsageRepo = new MaterialUsageRepository();

  // РђРЅР°Р»С–С‚РёРєР°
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
          .collect(Collectors.groupingBy(o -> o.getStatus() == null ? "РќР•Р’Р†Р”РћРњРћ" : o.getStatus(),
              Collectors.counting()));

      java.util.Map<String, String> statusMap = new java.util.HashMap<>();
      statusMap.put("NEW", "РќРћР’РР™");
      statusMap.put("IN_PROGRESS", "Р’ РџР РћР¦Р•РЎР†");
      statusMap.put("FITTING", "РџР РРњР†Р РљРђ");
      statusMap.put("READY", "Р“РћРўРћР’Рћ");
      statusMap.put("DELIVERED", "Р’РР”РђРќРћ");

      ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
      for (java.util.Map.Entry<String, Long> entry : statusCounts.entrySet()) {
        String localized = statusMap.getOrDefault(entry.getKey(), entry.getKey());
        pieChartData.add(
            new PieChart.Data(localized + " (" + entry.getValue() + ")", entry.getValue()));
      }
      ordersPieChart.setData(pieChartData);
    } catch (Exception e) {
      System.err.println("РџРѕРјРёР»РєР° РѕРЅРѕРІР»РµРЅРЅСЏ Р°РЅР°Р»С–С‚РёРєРё: " + e.getMessage());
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
        mainTabPane.getTabs().removeIf(t -> !t.getText().equals("Р—Р°РјРѕРІР»РµРЅРЅСЏ"));
      } else if ("RECEPTIONIST".equals(role)) {
        mainTabPane.getTabs().removeIf(
            t -> t.getText().equals("РџСЂР°С†С–РІРЅРёРєРё") || t.getText().equals("РџРѕСЃР»СѓРіРё") || t.getText()
                .equals("РђРЅР°Р»С–С‚РёРєР°"));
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

    // Р”РѕРґР°С”РјРѕ Р»С–СЃРµРЅРµСЂ РґР»СЏ РїРѕС€СѓРєСѓ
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
    // РЇРєС‰Рѕ РїРѕР»Рµ РїРѕС€СѓРєСѓ РїСѓСЃС‚Рµ - РїРѕРєР°Р·СѓС”РјРѕ РІСЃС–С…
    if (query == null || query.trim().isEmpty()) {
      refreshClients();
      return;
    }
    String lowerCaseQuery = query.toLowerCase();

    // РЁСѓРєР°С”РјРѕ РїРѕ С–РјРµРЅС– Р°Р±Рѕ РїСЂС–Р·РІРёС‰Сѓ (Р±РµР· СѓСЂР°С…СѓРІР°РЅРЅСЏ СЂРµРіС–СЃС‚СЂСѓ)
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
    a.setTitle("РџРѕРјРёР»РєР° РІР°Р»С–РґР°С†С–С—");
    a.setHeaderText(null);
    a.setContentText(msg);
    a.show();
  }

  private boolean validateClientData(String fName, String lName, String phone, String email) {
    if (fName == null || !fName.matches("^[A-Za-zРђ-РЇР°-СЏР†С–Р‡С—Р„С”ТђТ‘\\s\\-']{2,}$")) {
      showError("Р†Рј'СЏ РїРѕРІРёРЅРЅРѕ РјС–СЃС‚РёС‚Рё Р»РёС€Рµ Р»С–С‚РµСЂРё С‚Р° Р±СѓС‚Рё РЅРµ РєРѕСЂРѕС‚С€РёРј Р·Р° 2 СЃРёРјРІРѕР»Рё!");
      return false;
    }
    if (lName == null || !lName.matches("^[A-Za-zРђ-РЇР°-СЏР†С–Р‡С—Р„С”ТђТ‘\\s\\-']{2,}$")) {
      showError("РџСЂС–Р·РІРёС‰Рµ РїРѕРІРёРЅРЅРѕ РјС–СЃС‚РёС‚Рё Р»РёС€Рµ Р»С–С‚РµСЂРё С‚Р° Р±СѓС‚Рё РЅРµ РєРѕСЂРѕС‚С€РёРј Р·Р° 2 СЃРёРјРІРѕР»Рё!");
      return false;
    }
    if (phone == null || !phone.matches("^\\+?\\d{10,15}$")) {
      showError("РќРµРІС–СЂРЅРёР№ С„РѕСЂРјР°С‚ С‚РµР»РµС„РѕРЅСѓ! РћС‡С–РєСѓС”С‚СЊСЃСЏ РІС–Рґ 10 РґРѕ 15 С†РёС„СЂ.");
      return false;
    }
    if (email != null && !email.isEmpty() && !email.matches(
        "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
      showError("РќРµРІС–СЂРЅРёР№ С„РѕСЂРјР°С‚ email! (РїСЂРёРєР»Р°Рґ: name@gmail.com)");
      return false;
    }
    return true;
  }

  @FXML
  public void onSaveMeasurements() {
    Client c = clientsTable.getSelectionModel().getSelectedItem();
    if (c == null) {
      Alert a = new Alert(Alert.AlertType.WARNING, "Р’РёР±РµСЂС–С‚СЊ РєР»С–С”РЅС‚Р° Р· С‚Р°Р±Р»РёС†С–");
      a.show();
      return;
    }

    try {
      if (measHeightField.getText().isEmpty()) {
        throw new IllegalArgumentException(
            "РџРѕР»Рµ 'Р—СЂС–СЃС‚' С” РѕР±РѕРІ'СЏР·РєРѕРІРёРј! Р‘СѓРґСЊ Р»Р°СЃРєР°, РІРІРµРґС–С‚СЊ Р·СЂС–СЃС‚ РєР»С–С”РЅС‚Р°.");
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
      Alert a = new Alert(Alert.AlertType.INFORMATION, "РњС–СЂРєРё СѓСЃРїС–С€РЅРѕ Р·Р±РµСЂРµР¶РµРЅРѕ!");
      a.setHeaderText(null);
      a.show();
    } catch (Exception e) {
      Alert a = new Alert(Alert.AlertType.ERROR, "РџРѕРјРёР»РєР° РІРІРѕРґСѓ: РїРµСЂРµРІС–СЂС‚Рµ С‡РёСЃР»Р°");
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
      showError("РљР»С–С”РЅС‚ Р· С‚Р°РєРёРј РЅРѕРјРµСЂРѕРј С‚РµР»РµС„РѕРЅСѓ РІР¶Рµ С–СЃРЅСѓС”! Р’РёРєРѕСЂРёСЃС‚РѕРІСѓР№С‚Рµ РєРЅРѕРїРєСѓ 'РћРЅРѕРІРёС‚Рё'.");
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
      showError("РћР±РµСЂС–С‚СЊ РєР»С–С”РЅС‚Р° Р· С‚Р°Р±Р»РёС†С–!");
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
    if (fName == null || !fName.matches("^[A-Za-zРђ-РЇР°-СЏР†С–Р‡С—Р„С”ТђТ‘\\s\\-']{2,}$")) {
      showError("Р†Рј'СЏ РїРѕРІРёРЅРЅРѕ РјС–СЃС‚РёС‚Рё Р»РёС€Рµ Р»С–С‚РµСЂРё С‚Р° Р±СѓС‚Рё РЅРµ РєРѕСЂРѕС‚С€РёРј Р·Р° 2 СЃРёРјРІРѕР»Рё!");
      return false;
    }
    if (lName == null || !lName.matches("^[A-Za-zРђ-РЇР°-СЏР†С–Р‡С—Р„С”ТђТ‘\\s\\-']{2,}$")) {
      showError("РџСЂС–Р·РІРёС‰Рµ РїРѕРІРёРЅРЅРѕ РјС–СЃС‚РёС‚Рё Р»РёС€Рµ Р»С–С‚РµСЂРё С‚Р° Р±СѓС‚Рё РЅРµ РєРѕСЂРѕС‚С€РёРј Р·Р° 2 СЃРёРјРІРѕР»Рё!");
      return false;
    }
    if (role == null || !(role.equals("ADMIN") || role.equals("MASTER") || role.equals(
        "RECEPTIONIST"))) {
      showError("РџРѕСЃР°РґР° РїРѕРІРёРЅРЅР° Р±СѓС‚Рё РѕРґРЅС–С”СЋ Р·: ADMIN, MASTER, RECEPTIONIST!");
      return false;
    }
    if (email == null || !email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
      showError("РќРµРІС–СЂРЅРёР№ С„РѕСЂРјР°С‚ email!");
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
      showError("РџСЂР°С†С–РІРЅРёРє Р· С‚Р°РєРёРј email РІР¶Рµ С–СЃРЅСѓС”! Р’РёРєРѕСЂРёСЃС‚РѕРІСѓР№С‚Рµ РєРЅРѕРїРєСѓ 'РћРЅРѕРІРёС‚Рё'.");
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
      showError("РћР±РµСЂС–С‚СЊ СЃРїС–РІСЂРѕР±С–С‚РЅРёРєР° Р· С‚Р°Р±Р»РёС†С–!");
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
        throw new IllegalArgumentException("Р—Р°РїРѕРІРЅС–С‚СЊ РІСЃС– РїРѕР»СЏ РґР»СЏ РјР°С‚РµСЂС–Р°Р»Сѓ!");
      }
      String matName = matNameField.getText();
      if (matList.stream().anyMatch(m -> m.getMaterialName().equalsIgnoreCase(matName))) {
        throw new IllegalArgumentException(
            "РњР°С‚РµСЂС–Р°Р» Р· С‚Р°РєРѕСЋ РЅР°Р·РІРѕСЋ РІР¶Рµ С–СЃРЅСѓС”! Р’РёРєРѕСЂРёСЃС‚РѕРІСѓР№С‚Рµ РєРЅРѕРїРєСѓ 'РћРЅРѕРІРёС‚Рё'.");
      }
      BigDecimal price = new BigDecimal(matPriceField.getText());
      BigDecimal qty = new BigDecimal(matQtyField.getText());
      if (price.compareTo(BigDecimal.ZERO) < 0 || qty.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Р¦С–РЅР° С‚Р° РєС–Р»СЊРєС–СЃС‚СЊ РЅРµ РјРѕР¶СѓС‚СЊ Р±СѓС‚Рё РІС–Рґ'С”РјРЅРёРјРё!");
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
      showError("Р¦С–РЅР° С‚Р° РєС–Р»СЊРєС–СЃС‚СЊ РјР°СЋС‚СЊ Р±СѓС‚Рё С‡РёСЃР»Р°РјРё (РЅР°РїСЂРёРєР»Р°Рґ, 150.50)");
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
          throw new IllegalArgumentException("Р—Р°РїРѕРІРЅС–С‚СЊ РІСЃС– РїРѕР»СЏ РґР»СЏ РјР°С‚РµСЂС–Р°Р»Сѓ!");
        }
        BigDecimal price = new BigDecimal(matPriceField.getText());
        BigDecimal qty = new BigDecimal(matQtyField.getText());
        if (price.compareTo(BigDecimal.ZERO) < 0 || qty.compareTo(BigDecimal.ZERO) < 0) {
          throw new IllegalArgumentException("Р¦С–РЅР° С‚Р° РєС–Р»СЊРєС–СЃС‚СЊ РЅРµ РјРѕР¶СѓС‚СЊ Р±СѓС‚Рё РІС–Рґ'С”РјРЅРёРјРё!");
        }
        m.setMaterialName(matNameField.getText());
        m.setUnit(matUnitField.getText());
        m.setPricePerUnit(price);
        m.setStockQuantity(qty);
        matRepo.update(m);
        refreshMaterials();
      } catch (NumberFormatException e) {
        showError("Р¦С–РЅР° С‚Р° РєС–Р»СЊРєС–СЃС‚СЊ РјР°СЋС‚СЊ Р±СѓС‚Рё С‡РёСЃР»Р°РјРё.");
      } catch (Exception e) {
        showError(e.getMessage());
      }
    } else {
      showError("Р’РёР±РµСЂС–С‚СЊ РјР°С‚РµСЂС–Р°Р» Р· С‚Р°Р±Р»РёС†С–!");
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
        throw new IllegalArgumentException("Р—Р°РїРѕРІРЅС–С‚СЊ РЅР°Р·РІСѓ С‚Р° С†С–РЅСѓ РїРѕСЃР»СѓРіРё!");
      }
      String sName = srvNameField.getText();
      if (srvList.stream().anyMatch(s -> s.getServiceName().equalsIgnoreCase(sName))) {
        throw new IllegalArgumentException(
            "РџРѕСЃР»СѓРіР° Р· С‚Р°РєРѕСЋ РЅР°Р·РІРѕСЋ РІР¶Рµ С–СЃРЅСѓС”! Р’РёРєРѕСЂРёСЃС‚РѕРІСѓР№С‚Рµ РєРЅРѕРїРєСѓ 'РћРЅРѕРІРёС‚Рё'.");
      }
      BigDecimal price = new BigDecimal(srvPriceField.getText());
      if (price.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Р¦С–РЅР° РЅРµ РјРѕР¶Рµ Р±СѓС‚Рё РІС–Рґ'С”РјРЅРѕСЋ!");
      }

      Service s = Service.builder().serviceName(sName)
          .description(srvDescField.getText())
          .basePrice(price).build();
      srvRepo.save(s);
      refreshServices();
      clearSrvFields();
    } catch (NumberFormatException e) {
      showError("Р¦С–РЅР° РјР°С” Р±СѓС‚Рё С‡РёСЃР»РѕРј!");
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
          throw new IllegalArgumentException("Р—Р°РїРѕРІРЅС–С‚СЊ РЅР°Р·РІСѓ С‚Р° С†С–РЅСѓ РїРѕСЃР»СѓРіРё!");
        }
        BigDecimal price = new BigDecimal(srvPriceField.getText());
        if (price.compareTo(BigDecimal.ZERO) < 0) {
          throw new IllegalArgumentException("Р¦С–РЅР° РЅРµ РјРѕР¶Рµ Р±СѓС‚Рё РІС–Рґ'С”РјРЅРѕСЋ!");
        }

        s.setServiceName(srvNameField.getText());
        s.setDescription(srvDescField.getText());
        s.setBasePrice(price);
        srvRepo.update(s);
        refreshServices();
      } catch (NumberFormatException e) {
        showError("Р¦С–РЅР° РјР°С” Р±СѓС‚Рё С‡РёСЃР»РѕРј!");
      } catch (Exception e) {
        showError(e.getMessage());
      }
    } else {
      showError("Р’РёР±РµСЂС–С‚СЊ РїРѕСЃР»СѓРіСѓ Р· С‚Р°Р±Р»РёС†С–!");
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
        return s == null ? "" : s.getServiceName() + " (" + s.getBasePrice() + " РіСЂРЅ)";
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
    statusMap.put("NEW", "РќРћР’РР™");
    statusMap.put("IN_PROGRESS", "Р’ РџР РћР¦Р•РЎР†");
    statusMap.put("FITTING", "РџР РРњР†Р РљРђ");
    statusMap.put("READY", "Р“РћРўРћР’Рћ");
    statusMap.put("DELIVERED", "Р’РР”РђРќРћ");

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

    // Р—Р°РїРѕРІРЅРµРЅРЅСЏ ComboBox РјР°С‚РµСЂС–Р°Р»Р°РјРё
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
    ordTotalLabel.setText("РЎСѓРјР°: " + total.toString() + " РіСЂРЅ");
  }

  @FXML
  public void onAddTempMaterialUsage() {
    Material m = matUsageComboBox.getSelectionModel().getSelectedItem();
    if (m == null) {
      showError("Р’РёР±РµСЂС–С‚СЊ РјР°С‚РµСЂС–Р°Р»");
      return;
    }
    try {
      BigDecimal qty = new BigDecimal(matUsageQtyField.getText());
      if (qty.compareTo(BigDecimal.ZERO) <= 0) {
        showError("РљС–Р»СЊРєС–СЃС‚СЊ РїРѕРІРёРЅРЅР° Р±СѓС‚Рё Р±С–Р»СЊС€Рµ РЅСѓР»СЏ!");
        return;
      }
      if (m.getStockQuantity().compareTo(qty) < 0) {
        showError("РќРµРґРѕСЃС‚Р°С‚РЅСЊРѕ РјР°С‚РµСЂС–Р°Р»Сѓ РЅР° СЃРєР»Р°РґС–! Р—Р°Р»РёС€РѕРє: " + m.getStockQuantity());
        return;
      }

      MaterialUsage mu = MaterialUsage.builder()
          .materialId(m.getId())
          .quantityUsed(qty)
          .build();

      tempMaterialUsages.add(mu);

      // Р’С–РґРЅС–РјР°С”РјРѕ РІС–Рґ СЃРєР»Р°РґСѓ С‚РёРјС‡Р°СЃРѕРІРѕ РІ РїР°Рј'СЏС‚С– РїСЂРѕРіСЂР°РјРё (С„С–РєСЃСѓС”С‚СЊСЃСЏ РІ Р‘Р” РїСЂРё Р·Р±РµСЂРµР¶РµРЅРЅС– Р·Р°РјРѕРІР»РµРЅРЅСЏ)
      m.setStockQuantity(m.getStockQuantity().subtract(qty));
      matRepo.update(m);
      refreshMaterials();

      renderMatUsageListView();
      calculateOrderTotal();
      matUsageQtyField.clear();
    } catch (Exception e) {
      showError("РќРµРєРѕСЂРµРєС‚РЅР° РєС–Р»СЊРєС–СЃС‚СЊ");
    }
  }

  @FXML
  public void onRemoveTempMaterialUsage() {
    int idx = matUsageListView.getSelectionModel().getSelectedIndex();
    if (idx >= 0 && idx < tempMaterialUsages.size()) {
      MaterialUsage mu = tempMaterialUsages.remove(idx);

      // РџРѕРІРµСЂС‚Р°С”РјРѕ РЅР° СЃРєР»Р°Рґ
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
      showError("Р’РёР±РµСЂС–С‚СЊ РјР°С‚РµСЂС–Р°Р» Р·С– СЃРїРёСЃРєСѓ РґР»СЏ РІРёРґР°Р»РµРЅРЅСЏ!");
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
        throw new IllegalArgumentException("Р‘СѓРґСЊ Р»Р°СЃРєР°, РѕР±РµСЂС–С‚СЊ РєР»С–С”РЅС‚Р°, РјР°Р№СЃС‚СЂР° С‚Р° РїРѕСЃР»СѓРіСѓ!");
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
            "РўР°РєРµ Р·Р°РјРѕРІР»РµРЅРЅСЏ РІР¶Рµ С–СЃРЅСѓС”! РЇРєС‰Рѕ РІРё С…РѕС‡РµС‚Рµ Р·РјС–РЅРёС‚Рё Р№РѕРіРѕ РґР°РЅС–, СЃРєРѕСЂРёСЃС‚Р°Р№С‚РµСЃСЊ РєРЅРѕРїРєРѕСЋ 'РћРЅРѕРІРёС‚Рё'.");
      }

      Order o = Order.builder().clientId(clientId)
          .assignedMasterId(masterId).orderDate(java.time.LocalDateTime.now())
          .status(status).totalPrice(price)
          .build();

      // Р—Р±РµСЂС–РіР°С”РјРѕ Р·Р°РјРѕРІР»РµРЅРЅСЏ
      o = ordRepo.save(o);

      // Р—Р±РµСЂС–РіР°С”РјРѕ РїРѕСЃР»СѓРіСѓ
      ordItemRepo.save(OrderItem.builder()
          .orderId(o.getId())
          .serviceId(ordServiceComboBox.getValue().getId())
          .quantity(1)
          .price(ordServiceComboBox.getValue().getBasePrice())
          .build());

      // Р—Р±РµСЂС–РіР°С”РјРѕ РјР°С‚РµСЂС–Р°Р»Рё
      for (MaterialUsage mu : tempMaterialUsages) {
        mu.setOrderId(o.getId());
        matUsageRepo.save(mu);
      }

      refreshOrders();
      clearOrdFields();
      new Alert(Alert.AlertType.INFORMATION, "Р—Р°РјРѕРІР»РµРЅРЅСЏ СѓСЃРїС–С€РЅРѕ СЃС‚РІРѕСЂРµРЅРѕ!").show();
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
          throw new IllegalArgumentException("Р‘СѓРґСЊ Р»Р°СЃРєР°, РѕР±РµСЂС–С‚СЊ РєР»С–С”РЅС‚Р°, РјР°Р№СЃС‚СЂР° С‚Р° РїРѕСЃР»СѓРіСѓ!");
        }
        String newStatus =
            ordStatusComboBox.getValue() != null ? ordStatusComboBox.getValue() : o.getStatus();
        if (!"NEW".equals(newStatus)) {
          if (tempMaterialUsages.isEmpty()) {
            throw new IllegalArgumentException(
                "Р©РѕР± РїРµСЂРµРІРµСЃС‚Рё Р·Р°РјРѕРІР»РµРЅРЅСЏ РІ СЂРѕР±РѕС‚Сѓ (СЃС‚Р°С‚СѓСЃ '" + newStatus
                    + "'), РїРѕС‚СЂС–Р±РЅРѕ РѕР±РѕРІ'СЏР·РєРѕРІРѕ СЃРїРёСЃР°С‚Рё С…РѕС‡Р° Р± РѕРґРёРЅ РјР°С‚РµСЂС–Р°Р»!");
          }
        }

        o.setClientId(ordClientComboBox.getValue().getId());
        o.setAssignedMasterId(ordEmpComboBox.getValue().getId());
        o.setStatus(newStatus);

        BigDecimal price = new BigDecimal(ordTotalLabel.getText().replaceAll("[^0-9.]", ""));
        o.setTotalPrice(price);

        ordRepo.update(o);

        // РћРЅРѕРІР»СЋС”РјРѕ РїРѕСЃР»СѓРіСѓ
        ordItemRepo.deleteByOrderId(o.getId());
        ordItemRepo.save(OrderItem.builder()
            .orderId(o.getId())
            .serviceId(ordServiceComboBox.getValue().getId())
            .quantity(1)
            .price(ordServiceComboBox.getValue().getBasePrice())
            .build());

        // РћРЅРѕРІР»СЋС”РјРѕ РјР°С‚РµСЂС–Р°Р»Рё (С‚С– С‰Рѕ РІР¶Рµ С”, РјРё РЅРµ РїРѕРІРµСЂС‚Р°Р»Рё РЅР° СЃРєР»Р°Рґ Сѓ Р‘Р”, С‚РѕРјСѓ СЃРїРѕС‡Р°С‚РєСѓ РїРѕРІРµСЂРЅРµРјРѕ С–СЃРЅСѓСЋС‡С–, Р° РїРѕС‚С–Рј Р·Р±РµСЂРµР¶РµРјРѕ РЅРѕРІС–)
        matUsageRepo.deleteByOrderId(o.getId());
        
        for (MaterialUsage mu : tempMaterialUsages) {
          mu.setOrderId(o.getId());
          matUsageRepo.save(mu);
        }

        refreshOrders();
        new Alert(Alert.AlertType.INFORMATION, "Р—Р°РјРѕРІР»РµРЅРЅСЏ СѓСЃРїС–С€РЅРѕ РѕРЅРѕРІР»РµРЅРѕ!").show();
      } catch (Exception e) {
        showError(e.getMessage());
      }
    } else {
      showError("РЎРїРѕС‡Р°С‚РєСѓ РІРёР±РµСЂС–С‚СЊ Р·Р°РјРѕРІР»РµРЅРЅСЏ Р· С‚Р°Р±Р»РёС†С–!");
    }
  }

  @FXML
  public void onOrdDelete() {
    Order o = ordersTable.getSelectionModel().getSelectedItem();
    if (o != null) {
      // РџРѕРІРµСЂС‚Р°С”РјРѕ РјР°С‚РµСЂС–Р°Р»Рё РЅР° СЃРєР»Р°Рґ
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
    java.util.List<String> choices = java.util.Arrays.asList("РљР»С–С”РЅС‚Рё", "РЎРїС–РІСЂРѕР±С–С‚РЅРёРєРё",
        "РњР°С‚РµСЂС–Р°Р»Рё", "РџРѕСЃР»СѓРіРё", "Р—Р°РјРѕРІР»РµРЅРЅСЏ");
    javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>(
        "РљР»С–С”РЅС‚Рё", choices);
    dialog.setTitle("Р•РєСЃРїРѕСЂС‚ РІ Excel");
    dialog.setHeaderText("Р’РёР±РµСЂС–С‚СЊ, СЏРєС– РґР°РЅС– РІРё С…РѕС‡РµС‚Рµ РµРєСЃРїРѕСЂС‚СѓРІР°С‚Рё:");
    dialog.setContentText("РўР°Р±Р»РёС†СЏ:");

    java.util.Optional<String> result = dialog.showAndWait();
    result.ifPresent(choice -> {
      try {
        String fileName = "atelier_export.csv";
        java.io.File file = new java.io.File(
            System.getProperty("user.home") + "/Desktop/" + fileName);
        try (java.io.PrintWriter writer = new java.io.PrintWriter(file,
            java.nio.charset.StandardCharsets.UTF_8)) {
          writer.write('\ufeff'); // BOM for Excel

          if (choice.equals("РљР»С–С”РЅС‚Рё")) {
            writer.println("ID;Р†Рј'СЏ;РџСЂС–Р·РІРёС‰Рµ;РўРµР»РµС„РѕРЅ;Email");
            for (com.mysuperproject.atelier.entity.Client c : clientList) {
              writer.printf("%d;%s;%s;\t%s;%s%n", c.getId(), c.getFirstName(), c.getLastName(),
                  c.getPhoneNumber(), c.getEmail() != null ? c.getEmail() : "");
            }
          } else if (choice.equals("РЎРїС–РІСЂРѕР±С–С‚РЅРёРєРё")) {
            writer.println("ID;Р†Рј'СЏ;РџСЂС–Р·РІРёС‰Рµ;РџРѕСЃР°РґР°;Email");
            for (com.mysuperproject.atelier.entity.User e : userList) {
              writer.printf("%d;%s;%s;%s;\t%s%n", e.getId(), e.getFirstName(), e.getLastName(),
                  e.getRole(), e.getEmail());
            }
          } else if (choice.equals("РњР°С‚РµСЂС–Р°Р»Рё")) {
            writer.println("ID;РќР°Р·РІР° РјР°С‚РµСЂС–Р°Р»Сѓ;РћРґРёРЅРёС†СЏ РІРёРјС–СЂСѓ;Р¦С–РЅР° Р·Р° РѕРґРёРЅРёС†СЋ");
            for (com.mysuperproject.atelier.entity.Material m : matList) {
              writer.printf("%d;%s;%s;%s%n", m.getId(), m.getMaterialName(), m.getUnit(),
                  m.getPricePerUnit().toString());
            }
          } else if (choice.equals("РџРѕСЃР»СѓРіРё")) {
            writer.println("ID;РќР°Р·РІР° РїРѕСЃР»СѓРіРё;РћРїРёСЃ;Р‘Р°Р·РѕРІР° С†С–РЅР°");
            for (com.mysuperproject.atelier.entity.Service s : srvList) {
              writer.printf("%d;%s;%s;%s%n", s.getId(), s.getServiceName(), s.getDescription(),
                  s.getBasePrice().toString());
            }
          } else if (choice.equals("Р—Р°РјРѕРІР»РµРЅРЅСЏ")) {
            writer.println("ID;ID РљР»С–С”РЅС‚Р°;ID РЎРїС–РІСЂРѕР±С–С‚РЅРёРєР°;Р”Р°С‚Р°;РЎС‚Р°С‚СѓСЃ;Р—Р°РіР°Р»СЊРЅР° С†С–РЅР°");
            for (com.mysuperproject.atelier.entity.Order o : ordList) {
              writer.printf("%d;%d;%d;%s;%s;%s%n", o.getId(), o.getClientId(),
                  o.getAssignedMasterId(), o.getOrderDate().toString(), o.getStatus(),
                  o.getTotalPrice() != null ? o.getTotalPrice().toString() : "0");
            }
          }
        }
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Р•РєСЃРїРѕСЂС‚ СѓСЃРїС–С€РЅРёР№");
        alert.setHeaderText(null);
        alert.setContentText(
            "Р”Р°РЅС– (" + choice + ") СѓСЃРїС–С€РЅРѕ РµРєСЃРїРѕСЂС‚РѕРІР°РЅРѕ РЅР° Р РѕР±РѕС‡РёР№ СЃС‚С–Р» Сѓ С„Р°Р№Р» " + fileName);
        alert.showAndWait();
      } catch (Exception e) {
        e.printStackTrace();
      }
    });
  }

  @FXML
  public void onLogout() {
    SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Р’С…С–Рґ РІ СЃРёСЃС‚РµРјСѓ",
        400, 600);
  }

  @FXML
  public void onReset2FA() {
    java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(
        LoginController.class);
    prefs.putBoolean("admin_2fa_setup_done", false);

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("2FA РЎРєРёРЅСѓС‚Рѕ");
    alert.setHeaderText(null);
    alert.setContentText(
        "РќР°Р»Р°С€С‚СѓРІР°РЅРЅСЏ 2FA РґР»СЏ Р°РґРјС–РЅС–СЃС‚СЂР°С‚РѕСЂР° СЃРєРёРЅСѓС‚Рѕ.\nР’Р°СЃ Р±СѓРґРµ РІРёРІРµРґРµРЅРѕ Р· СЃРёСЃС‚РµРјРё. РџСЂРё РЅР°СЃС‚СѓРїРЅРѕРјСѓ РІС…РѕРґС– РІР°Рј Р±СѓРґРµ РїРѕРєР°Р·Р°РЅРѕ СЃРµРєСЂРµС‚РЅРёР№ РєР»СЋС‡ РґР»СЏ РїС–РґРєР»СЋС‡РµРЅРЅСЏ РЅРѕРІРѕРіРѕ РїСЂРёСЃС‚СЂРѕСЋ (С‚РµР»РµС„РѕРЅСѓ).");
    alert.showAndWait();

    onLogout();
  }

  @FXML
  public void onToggleTheme() {
    SceneManager.toggleTheme();
  }
}
