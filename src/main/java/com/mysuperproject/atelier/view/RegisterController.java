package com.mysuperproject.atelier.view;

import com.mysuperproject.atelier.entity.User;
import com.mysuperproject.atelier.infrastructure.mail.SmtpEmailSender;
import com.mysuperproject.atelier.infrastructure.security.SHA256PasswordHasher;
import com.mysuperproject.atelier.repository.UserRepository;
import com.mysuperproject.atelier.service.AuthService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    
    @FXML private VBox registerFormBox;
    @FXML private VBox verificationBox;
    @FXML private TextField codeField;
    
    @FXML private Label errorLabel;
    @FXML private Button registerButton;

    private AuthService authService;
    private String actualCode;
    private User pendingUser;

    @FXML
    public void initialize() {
        UserRepository repo = new UserRepository();
        authService = new AuthService(repo, new SHA256PasswordHasher(), new SmtpEmailSender());
    }

    @FXML
    public void onRegister() {
        errorLabel.setText("");
        String fname = firstNameField.getText();
        String lname = lastNameField.getText();
        String email = emailField.getText();
        String pwd = passwordField.getText();

        if (fname == null || fname.isEmpty() || lname == null || lname.isEmpty() || email == null || email.isEmpty() || pwd == null || pwd.isEmpty()) {
            errorLabel.setText("РЈСЃС– РїРѕР»СЏ С” РѕР±РѕРІ'СЏР·РєРѕРІРёРјРё!");
            return;
        }
        
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errorLabel.setText("РќРµРІС–СЂРЅРёР№ С„РѕСЂРјР°С‚ email.");
            return;
        }

        pendingUser = User.builder()
                .firstName(fname)
                .lastName(lname)
                .email(email)
                .role("RECEPTIONIST")
                .build();

        registerButton.setDisable(true);
        registerButton.setText("Р’С–РґРїСЂР°РІРєР° Р»РёСЃС‚Р°...");

        Task<String> registerTask = new Task<>() {
            @Override
            protected String call() throws Exception {
                return authService.register(pendingUser, pwd);
            }
        };

        registerTask.setOnSucceeded(e -> {
            actualCode = registerTask.getValue();
            registerFormBox.setVisible(false);
            registerFormBox.setManaged(false);
            registerButton.setVisible(false);
            registerButton.setManaged(false);
            verificationBox.setVisible(true);
            verificationBox.setManaged(true);
        });

        registerTask.setOnFailed(e -> {
            errorLabel.setText(registerTask.getException().getMessage());
            registerButton.setDisable(false);
            registerButton.setText("Р—Р°СЂРµС”СЃС‚СЂСѓРІР°С‚РёСЃСЏ");
        });

        new Thread(registerTask).start();
    }

    @FXML
    public void onVerify() {
        String inputCode = codeField.getText();
        if (authService.verifyEmail(pendingUser.getEmail(), inputCode, actualCode)) {
            SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Р’С…С–Рґ РІ СЃРёСЃС‚РµРјСѓ", 400, 600);
        } else {
            errorLabel.setText("РќРµРІС–СЂРЅРёР№ РєРѕРґ!");
        }
    }

    @FXML
    public void onBack() {
        SceneManager.switchScene("/com/mysuperproject/atelier/view/login_view.fxml", "Р’С…С–Рґ РІ СЃРёСЃС‚РµРјСѓ", 400, 600);
    }
    
    @FXML
    public void onToggleTheme() {
        SceneManager.toggleTheme();
    }
}
