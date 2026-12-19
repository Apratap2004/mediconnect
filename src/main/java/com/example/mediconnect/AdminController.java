package com.example.mediconnect;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.regex.Pattern;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final List<String> SPECIALIZATIONS = List.of(
            "Cardiology", "Dermatology", "Orthopedics", "Neurology", "Pediatrics", "General Physician");
    private final UserRepository users;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final FeedbackRepository feedback;
    private final ContactMessageRepository messages;
    private final InventoryItemRepository inventory;
    private final ViewService views;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminController(UserRepository users, DoctorRepository doctors, AppointmentRepository appointments,
                           FeedbackRepository feedback, ContactMessageRepository messages,
                           InventoryItemRepository inventory, ViewService views) {
        this.users = users;
        this.doctors = doctors;
        this.appointments = appointments;
        this.feedback = feedback;
        this.messages = messages;
        this.inventory = inventory;
        this.views = views;
    }

    private static String clean(String label) {
        return label == null ? "" : label.replace("|", " ");
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("userCount", users.count());
        model.addAttribute("doctorCount", doctors.count());
        model.addAttribute("appointmentCount", appointments.count());
        model.addAttribute("pendingCount", appointments.countByStatus("PENDING"));
        model.addAttribute("messageCount", messages.count());
        List<InventoryItem> items = inventory.findAll();
        BigDecimal spend = items.stream().map(InventoryItem::getCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("spend", spend);

        // Chart data: values are joined with "|" and read by static/js/charts.js
        List<Appointment> all = appointments.findAll();
        List<String> statuses = List.of("PENDING", "APPROVED", "COMPLETED", "CANCELLED");
        model.addAttribute("statusLabels", String.join("|", statuses));
        model.addAttribute("statusValues", statuses.stream()
                .map(st -> String.valueOf(all.stream().filter(a -> st.equals(a.getStatus())).count()))
                .collect(Collectors.joining("|")));

        Map<String, Long> perDoctor = new TreeMap<>();
        for (Appointment a : all) perDoctor.merge(clean(a.getDoctor().getName()), 1L, Long::sum);
        model.addAttribute("doctorLabels", String.join("|", perDoctor.keySet()));
        model.addAttribute("doctorValues", perDoctor.values().stream().map(String::valueOf).collect(Collectors.joining("|")));

        Map<String, BigDecimal> perCategory = new TreeMap<>();
        for (InventoryItem i : items) perCategory.merge(clean(i.getCategory()), i.getCost(), BigDecimal::add);
        model.addAttribute("inventoryLabels", String.join("|", perCategory.keySet()));
        model.addAttribute("inventoryValues", perCategory.values().stream()
                .map(BigDecimal::toPlainString).collect(Collectors.joining("|")));
        model.addAttribute("recent", views.rows(
                appointments.findAllByOrderByAppointmentDateDescSlotAsc().stream().limit(5).toList()));
        return "admin/dashboard";
    }

    private void fillUsers(Model model) {
        model.addAttribute("users", users.findAllByOrderByIdDesc());
        model.addAttribute("specializations", SPECIALIZATIONS);
    }

    @GetMapping("/admin/users")
    public String usersPage(Model model, @RequestParam(required = false) String added) {
        fillUsers(model);
        model.addAttribute("added", added != null);
        return "admin/users";
    }

    @PostMapping("/admin/doctors")
    @Transactional
    public String addDoctor(@RequestParam String fullName, @RequestParam String email,
                            @RequestParam String specialization, @RequestParam String password,
                            Model model) {
        fullName = fullName.trim();
        email = email.trim().toLowerCase();
        specialization = specialization.trim();
        String error = null;
        if (fullName.isEmpty() || fullName.length() > 80) error = "Please enter the doctor's name (up to 80 characters).";
        else if (email.length() > 120 || !EMAIL.matcher(email).matches()) error = "Please enter a valid email address.";
        else if (specialization.isEmpty() || specialization.length() > 60) error = "Please enter a specialization (up to 60 characters).";
        else if (password.length() < 8 || password.length() > 60) error = "Password must be 8 to 60 characters.";
        else if (users.findByEmail(email).isPresent()) error = "This email is already registered.";
        if (error != null) {
            fillUsers(model);
            model.addAttribute("error", error);
            return "admin/users";
        }
        User u = users.save(new User(fullName, email, encoder.encode(password), "DOCTOR"));
        Doctor d = new Doctor(fullName, specialization);
        d.setUserId(u.getId());
        doctors.save(d);
        return "redirect:/admin/users?added=1";
    }

    @GetMapping("/admin/appointments")
    public String allAppointments(Model model) {
        model.addAttribute("list", views.rows(appointments.findAllByOrderByAppointmentDateDescSlotAsc()));
        return "admin/appointments";
    }

    @GetMapping("/admin/feedback")
    public String allFeedback(Model model) {
        List<Feedback> list = feedback.findAllByOrderByIdDesc();
        Map<Long, String> names = new HashMap<>();
        users.findAllById(list.stream().map(Feedback::getPatientId).distinct().toList())
                .forEach(u -> names.put(u.getId(), u.getFullName()));
        model.addAttribute("list", list);
        model.addAttribute("names", names);
        return "admin/feedback";
    }

    @GetMapping("/admin/messages")
    public String allMessages(Model model) {
        model.addAttribute("list", messages.findAllByOrderByIdDesc());
        return "admin/messages";
    }
}
