package com.example.mediconnect;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.regex.Pattern;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final UserRepository users;
    private final LoginThrottle throttle;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    // Checked when the email does not exist, so both cases take about the same time.
    private final String dummyHash = encoder.encode("not-a-real-password");

    public AuthController(UserRepository users, LoginThrottle throttle) {
        this.users = users;
        this.throttle = throttle;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName, @RequestParam String email,
                           @RequestParam String password, Model model) {
        email = email.trim().toLowerCase();
        fullName = fullName.trim();
        if (fullName.isEmpty() || fullName.length() > 80 || email.length() > 120
                || !EMAIL.matcher(email).matches()) {
            model.addAttribute("error", "Please enter a valid name and email address.");
            return "register";
        }
        if (password.length() < 8 || password.length() > 60) {
            model.addAttribute("error", "Password must be 8 to 60 characters.");
            return "register";
        }
        if (users.findByEmail(email).isPresent()) {
            model.addAttribute("error", "This email is already registered.");
            return "register";
        }
        users.save(new User(fullName, email, encoder.encode(password), "PATIENT"));
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        String key = email.trim().toLowerCase();
        if (throttle.isBlocked(key)) {
            model.addAttribute("error", "Too many wrong attempts. Please try again after 15 minutes.");
            return "login";
        }
        User user = users.findByEmail(key).orElse(null);
        boolean ok = encoder.matches(password, user == null ? dummyHash : user.getPassword()) && user != null;
        if (!ok) {
            throttle.recordFailure(key);
            model.addAttribute("error", "Wrong email or password.");
            return "login";
        }
        throttle.reset(key);
        HttpSession session = request.getSession();
        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getFullName());
        session.setAttribute("userRole", user.getRole());
        request.changeSessionId();
        if ("DOCTOR".equals(user.getRole())) return "redirect:/doctor";
        if ("ADMIN".equals(user.getRole())) return "redirect:/admin";
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
