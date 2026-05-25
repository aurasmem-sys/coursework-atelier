package com.mysuperproject.atelier.view;

import com.mysuperproject.atelier.entity.User;
import com.mysuperproject.atelier.infrastructure.mail.SmtpEmailSender;
import com.mysuperproject.atelier.infrastructure.security.SHA256PasswordHasher;
import com.mysuperproject.atelier.repository.UserRepository;
import com.mysuperproject.atelier.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.prefs.Preferences;
import javafx.scene.layout.VBox;
import com.warrenstrange.googleauth.GoogleAuthenticator;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private VBox passwordBox;
    @FXML private Label errorLabel;
    @FXML private javafx.scene.control.Button loginButton;
    
    @FXML private VBox mfaBox;
    @FXML private TextField mfaCodeField;
    @FXML private Label mfaInstructionLabel;

    private AuthService authService;
    private GoogleAuthenticator gAuth = new GoogleAuthenticator();
    private final String ADMIN_2FA_SECRET = "ABCDEFGHIJKLMNOP"; // 16 symbol Base32 for Demo

    @FXML
    public void initialize() {
        UserRepository repo = new UserRepository();
        authService = new AuthService(repo, new SHA256PasswordHasher(), new SmtpEmailSender());
    }

    @FXML
    public void onLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.equals("admin@atelier.com")) {
            if (!mfaBox.isVisible()) {
                // Switch to 2FA mode
                passwordBox.setVisible(false);
                passwordBox.setManaged(false);
                mfaBox.setVisible(true);
                mfaBox.setManaged(true);
                loginButton.setText("РџС–РґС‚РІРµСЂРґРёС‚Рё РєРѕРґ");
                errorLabel.setText("");
                
                Preferences prefs = Preferences.userNodeForPackage(LoginController.class);
                boolean isSetupDone = prefs.getBoolean("admin_2fa_setup_done", false);
                
                if (!isSetupDone) {
                    errorLabel.setStyle("-fx-text-fill: -color-warning-fg;");
                    errorLabel.setText("Р—Р‘Р•Р Р•Р–Р†РўР¬ РљР›Р®Р§:\n" + ADMIN_2FA_SECRET + "\n(Р±С–Р»СЊС€Рµ РЅРµ РїРѕРєР°Р¶РµС‚СЊСЃСЏ)");
                } else {
                    mfaInstructionLabel.setText("Р’РІРµРґС–С‚СЊ 6-Р·РЅР°С‡РЅРёР№ РєРѕРґ Р· РґРѕРґР°С‚РєСѓ");
                }
                return;
            } else {
                // Verify 2FA code
                onVerifyAdminCode();
                return;
            }
        }

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
            errorLabel.setText("Р‘СѓРґСЊ Р»Р°СЃРєР°, Р·Р°РїРѕРІРЅС–С‚СЊ РІСЃС– РїРѕР»СЏ.");
            return;
        }

        try {
            User user = authService.login(email, password);
            com.mysuperproject.atelier.util.UserSession.setCurrentUser(user);
            System.out.println("Login successful for: " + user.getEmail() + " | Role: " + user.getRole());
            
            if ("ADMIN".equals(user.getRole())) {
                SceneManager.switchScene("/com/mysuperproject/atelier/view/main_view.fxml", "Atelier Management System (ADMIN)", 900, 700);
            } else {
                SceneManager.switchScene("/com/mysuperproject/atelier/view/main_view.fxml", "Atelier Management System", 900, 700);
            }
        } catch (IllegalArgumentException e) {
            errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
            errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
            errorLabel.setText("РљСЂРёС‚РёС‡РЅР° РїРѕРјРёР»РєР°: " + e.getMessage());
        }
    }

    private void onVerifyAdminCode() {
        String codeText = mfaCodeField.getText();
        if (codeText == null || codeText.isEmpty()) {
            errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
            errorLabel.setText("Р’РІРµРґС–С‚СЊ РєРѕРґ!");
            return;
        }
        
        try {
            int code = Integer.parseInt(codeText);
            boolean isCodeValid = gAuth.authorize(ADMIN_2FA_SECRET, code);
            
            if (isCodeValid) {
                Preferences prefs = Preferences.userNodeForPackage(LoginController.class);
                prefs.putBoolean("admin_2fa_setup_done", true);
                
                System.out.println("Google Auth successful!");
                com.mysuperproject.atelier.util.UserSession.setCurrentUser(new com.mysuperproject.atelier.repository.UserRepository().findByEmail("admin@atelier.com").orElse(null));
                SceneManager.switchScene("/com/mysuperproject/atelier/view/main_view.fxml", "Atelier Management System (ADMIN)", 900, 700);
            } else {
                errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
                errorLabel.setText("РќРµРІС–СЂРЅРёР№ РєРѕРґ! РЎРїСЂРѕР±СѓР№С‚Рµ С‰Рµ СЂР°Р·.");
            }
        } catch (NumberFormatException e) {
            errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
            errorLabel.setText("РљРѕРґ РјР°С” РјС–СЃС‚РёС‚Рё Р»РёС€Рµ С†РёС„СЂРё!");
        } catch (Exception e) {
            errorLabel.setStyle("-fx-text-fill: -color-danger-fg;");
            errorLabel.setText("РљСЂРёС‚РёС‡РЅР° РїРѕРјРёР»РєР°: " + e.getMessage());
        }
    }

    @FXML
    public void onGoToRegister() {
        SceneManager.switchScene("/com/mysuperproject/atelier/view/register_view.fxml", "Р РµС”СЃС‚СЂР°С†С–СЏ", 400, 550);
    }
    
    @FXML
    public void onGoToClientPortal() {
        SceneManager.switchScene("/com/mysuperproject/atelier/view/client_portal.fxml", "РџРѕСЂС‚Р°Р» РєР»С–С”РЅС‚Р°", 800, 600);
    }
    
    @FXML
    public void onToggleTheme() {
        SceneManager.toggleTheme();
    }
}
