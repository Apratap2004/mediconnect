package com.example.mediconnect;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PasswordResetController {
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final MailService mail;
    private final LoginThrottle throttle;
    private final String baseUrl;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public PasswordResetController(UserRepository users, PasswordResetTokenRepository tokens,
                                   MailService mail, LoginThrottle throttle,
                                   @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.users = users;
        this.tokens = tokens;
        this.mail = mail;
        this.throttle = throttle;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private static String hash(String raw) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private PasswordResetToken validToken(String raw) {
        if (raw == null || raw.isBlank()) return null;
        PasswordResetToken t = tokens.findByTokenHash(hash(raw)).orElse(null);
        if (t == null || t.getExpiresAt().isBefore(LocalDateTime.now())) return null;
        return t;
    }

    @GetMapping("/forgot")
    public String forgotPage() {
        return "forgot";
    }

    @PostMapping("/forgot")
    public String forgot(@RequestParam String email, Model model) {
        String clean = email.trim().toLowerCase();
        String key = "forgot:" + clean;
        // At most 5 reset requests per email in 15 minutes, so nobody can flood an inbox.
        if (!throttle.isBlocked(key)) {
            throttle.recordFailure(key);
            User user = users.findByEmail(clean).orElse(null);
            if (user != null) {
                byte[] b = new byte[32];
                new SecureRandom().nextBytes(b);
                String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
                tokens.deleteByUserId(user.getId());
                tokens.save(new PasswordResetToken(hash(raw), user.getId(), LocalDateTime.now().plusMinutes(30)));
                mail.sendResetLink(user.getEmail(), baseUrl + "/reset?token=" + raw);
            }
        }
        // The same answer whether or not the email exists, so nobody can find out who is registered.
        model.addAttribute("message", "If this email is registered, a reset link has been sent. It is valid for 30 minutes.");
        return "forgot";
    }

    @GetMapping("/reset")
    public String resetPage(@RequestParam(required = false) String token, Model model) {
        if (validToken(token) == null) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset";
        }
        model.addAttribute("token", token);
        return "reset";
    }

    @PostMapping("/reset")
    public String reset(@RequestParam String token, @RequestParam String password, Model model) {
        PasswordResetToken t = validToken(token);
        if (t == null) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset";
        }
        if (password.length() < 8 || password.length() > 60) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Password must be 8 to 60 characters.");
            return "reset";
        }
        User user = users.findById(t.getUserId()).orElse(null);
        if (user == null) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset";
        }
        user.setPassword(encoder.encode(password));
        users.save(user);
        tokens.deleteByUserId(user.getId());
        return "redirect:/login";
    }
}
