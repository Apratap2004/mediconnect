package com.example.mediconnect;

import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends emails when SMTP is configured. Without SMTP settings (for example on your own computer)
 * it only writes the link to the log, so you can still test the whole flow.
 */
@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final ObjectProvider<JavaMailSender> senderProvider;
    private final String from;

    public MailService(ObjectProvider<JavaMailSender> senderProvider, @Value("${app.mail.from:}") String from) {
        this.senderProvider = senderProvider;
        this.from = from == null ? "" : from.trim();
    }

    public void sendResetLink(String to, String link) {
        JavaMailSender sender = senderProvider.getIfAvailable();
        if (sender == null || from.isEmpty()) {
            log.info("DEV ONLY - email is not configured. Password reset link for {}: {}", to, link);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("MediConnect password reset");
        message.setText("Hello,\n\n"
                + "We received a request to reset your MediConnect password.\n"
                + "Open this link within 30 minutes to choose a new password:\n\n"
                + link + "\n\n"
                + "If you did not ask for this, you can ignore this email. Your password will not change.\n\n"
                + "MediConnect (demo project)");
        // Sent in the background so the page responds at the same speed whether or not the email exists.
        CompletableFuture.runAsync(() -> {
            try {
                sender.send(message);
            } catch (Exception e) {
                log.warn("Could not send the reset email: {}", e.getClass().getSimpleName());
            }
        });
    }
}
