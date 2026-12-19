package com.example.mediconnect;

import java.security.SecureRandom;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DemoData {
    private static final Logger log = LoggerFactory.getLogger(DemoData.class);

    private static String randomPassword() {
        String chars = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom rnd = new SecureRandom();
        StringBuilder pw = new StringBuilder();
        for (int i = 0; i < 14; i++) pw.append(chars.charAt(rnd.nextInt(chars.length())));
        return pw.toString();
    }

    @Bean
    CommandLineRunner seed(DoctorRepository doctors, UserRepository users, JdbcTemplate jdbc,
                           @Value("${ADMIN_PASSWORD:}") String adminPassword,
                           @Value("${DOCTOR_PASSWORD:}") String doctorPassword) {
        return args -> {
            // The database itself refuses two active bookings for the same doctor, date and time.
            try {
                jdbc.execute("CREATE UNIQUE INDEX IF NOT EXISTS ux_active_slot ON appointments "
                        + "(doctor_id, appointment_date, slot) WHERE status <> 'CANCELLED'");
            } catch (Exception e) {
                log.warn("Could not create the unique booking index: {}", e.getMessage());
            }

            if (doctors.count() == 0) {
                doctors.saveAll(List.of(
                        new Doctor("Dr. Demo Sharma", "Cardiology"),
                        new Doctor("Dr. Demo Verma", "Orthopedics"),
                        new Doctor("Dr. Demo Gupta", "Dermatology"),
                        new Doctor("Dr. Demo Singh", "General Physician")));
            }

            String doctorEmail = "doctor@demo.local";
            if (users.findByEmail(doctorEmail).isEmpty()) {
                boolean fromEnv = doctorPassword != null && doctorPassword.length() >= 12;
                String pw = fromEnv ? doctorPassword : randomPassword();
                Doctor d = doctors.findAll().get(0);
                User u = users.save(new User(d.getName(), doctorEmail,
                        new BCryptPasswordEncoder().encode(pw), "DOCTOR"));
                d.setUserId(u.getId());
                doctors.save(d);
                if (fromEnv) log.info("Demo doctor account created: {} (password from DOCTOR_PASSWORD)", doctorEmail);
                else log.info("DEV ONLY demo doctor login: {} / {}", doctorEmail, pw);
            }

            if (!users.existsByRole("ADMIN")) {
                boolean fromEnv = adminPassword != null && adminPassword.length() >= 12;
                String pw = fromEnv ? adminPassword : randomPassword();
                users.save(new User("Demo Admin", "admin@demo.local",
                        new BCryptPasswordEncoder().encode(pw), "ADMIN"));
                if (fromEnv) log.info("Admin account created: admin@demo.local (password from ADMIN_PASSWORD)");
                else log.info("DEV ONLY admin login: admin@demo.local / {}", pw);
            }
        };
    }
}
