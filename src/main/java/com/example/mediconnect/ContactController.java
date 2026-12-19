package com.example.mediconnect;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.regex.Pattern;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ContactController {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final long GAP_MS = 30_000;
    private final ContactMessageRepository messages;

    public ContactController(ContactMessageRepository messages) {
        this.messages = messages;
    }

    @GetMapping("/contact")
    public String page(Model model, @RequestParam(required = false) String sent) {
        model.addAttribute("sent", sent != null);
        return "contact";
    }

    @PostMapping("/contact")
    public String submit(@RequestParam String name, @RequestParam String email,
                         @RequestParam String subject, @RequestParam String message,
                         @RequestParam(defaultValue = "") String website,
                         HttpSession session, Model model) {
        // "website" is a hidden trap field: people leave it empty, spam bots fill it.
        if (!website.isBlank()) return "redirect:/contact?sent=1";

        name = name.trim();
        email = email.trim();
        subject = subject.trim();
        message = message.trim();
        String error = null;
        if (name.isEmpty() || name.length() > 100) error = "Please enter your name (up to 100 characters).";
        else if (email.length() > 120 || !EMAIL.matcher(email).matches()) error = "Please enter a valid email address.";
        else if (subject.isEmpty() || subject.length() > 150) error = "Please enter a subject (up to 150 characters).";
        else if (message.length() < 10 || message.length() > 2000) error = "Your message must be 10 to 2000 characters.";

        Long last = (Long) session.getAttribute("lastContact");
        if (error == null && last != null && System.currentTimeMillis() - last < GAP_MS) {
            error = "Please wait a few seconds before sending another message.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("sent", false);
            return "contact";
        }
        messages.save(new ContactMessage(name, email, subject, message, LocalDate.now()));
        session.setAttribute("lastContact", System.currentTimeMillis());
        return "redirect:/contact?sent=1";
    }
}
