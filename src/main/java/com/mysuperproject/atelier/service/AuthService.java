package com.mysuperproject.atelier.service;

import com.mysuperproject.atelier.entity.User;
import com.mysuperproject.atelier.infrastructure.mail.EmailSender;
import com.mysuperproject.atelier.infrastructure.security.PasswordHasher;
import com.mysuperproject.atelier.repository.UserRepository;

import java.util.Optional;
import java.util.Random;

public class AuthService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final EmailSender emailSender;

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher, EmailSender emailSender) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.emailSender = emailSender;
    }

    public String register(User user, String rawPassword) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required for registration");
        }
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        String hashedPassword = passwordHasher.hash(rawPassword);
        user.setPassword(hashedPassword);
        if (user.getRole() == null) {
            user.setRole("RECEPTIONIST"); // Р”РµС„РѕР»С‚РЅР° СЂРѕР»СЊ РґР»СЏ РЅРѕРІРёС…
        }

        User savedUser = userRepository.save(user);

        String verificationCode = String.format("%06d", new Random().nextInt(999999));
        
        String htmlBody = "<div style=\"font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 10px; background-color: #f9f9f9;\">"
                + "<h2 style=\"color: #2c3e50; text-align: center;\">Р’С–С‚Р°С”РјРѕ Сѓ СЃРёСЃС‚РµРјС– Atelier! вњ‚пёЏ</h2>"
                + "<p style=\"font-size: 16px; color: #555;\">РЁР°РЅРѕРІРЅРёР№(Р°) <b>" + user.getFirstName() + "</b>,</p>"
                + "<p style=\"font-size: 16px; color: #555;\">Р’Р°С€ Р°РєР°СѓРЅС‚ СѓСЃРїС–С€РЅРѕ СЃС‚РІРѕСЂРµРЅРѕ. Р”Р»СЏ Р·Р°РІРµСЂС€РµРЅРЅСЏ СЂРµС”СЃС‚СЂР°С†С–С— С‚Р° РїС–РґС‚РІРµСЂРґР¶РµРЅРЅСЏ РµР»РµРєС‚СЂРѕРЅРЅРѕС— РїРѕС€С‚Рё, Р±СѓРґСЊ Р»Р°СЃРєР°, РІРёРєРѕСЂРёСЃС‚РѕРІСѓР№С‚Рµ РЅР°СЃС‚СѓРїРЅРёР№ РєРѕРґ:</p>"
                + "<div style=\"background-color: #0078D7; color: #ffffff; padding: 15px; text-align: center; font-size: 24px; font-weight: bold; border-radius: 8px; margin: 20px 0; letter-spacing: 2px;\">"
                + verificationCode
                + "</div>"
                + "<p style=\"font-size: 14px; color: #888; text-align: center;\">РЇРєС‰Рѕ РІРё РЅРµ СЂРµС”СЃС‚СЂСѓРІР°Р»РёСЃСЏ Сѓ РЅР°С€С–Р№ СЃРёСЃС‚РµРјС–, РїСЂРѕСЃС‚Рѕ РїСЂРѕС–РіРЅРѕСЂСѓР№С‚Рµ С†РµР№ Р»РёСЃС‚.</p>"
                + "</div>";
        
        emailSender.sendEmail(savedUser.getEmail(), "РџС–РґС‚РІРµСЂРґР¶РµРЅРЅСЏ СЂРµС”СЃС‚СЂР°С†С–С— - Atelier", htmlBody);
        return verificationCode;
    }

    public boolean verifyEmail(String email, String inputCode, String actualCode) {
        return inputCode != null && inputCode.equals(actualCode);
    }

    public User login(String email, String rawPassword) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        User user = userOpt.get();
        if (!passwordHasher.verify(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return user;
    }
}
