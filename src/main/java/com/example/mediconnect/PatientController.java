package com.example.mediconnect;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PatientController {
    private final UserRepository users;
    private final AppointmentRepository appointments;
    private final MedicalRecordRepository records;
    private final ViewService views;

    public PatientController(UserRepository users, AppointmentRepository appointments,
                             MedicalRecordRepository records, ViewService views) {
        this.users = users;
        this.appointments = appointments;
        this.records = records;
        this.views = views;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long id = (Long) session.getAttribute("userId");
        User user = users.findById(id).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }
        List<Appointment> mine = appointments.findByPatientIdOrderByAppointmentDateAscSlotAsc(id);
        LocalDate today = LocalDate.now();
        List<Appointment> upcoming = mine.stream()
                .filter(a -> !a.getAppointmentDate().isBefore(today)
                        && ("PENDING".equals(a.getStatus()) || "APPROVED".equals(a.getStatus())))
                .toList();
        model.addAttribute("user", user);
        model.addAttribute("totalCount", mine.size());
        model.addAttribute("upcomingCount", upcoming.size());
        model.addAttribute("completedCount", mine.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count());
        model.addAttribute("recordCount", records.countByPatientId(id));
        model.addAttribute("upcoming", views.rows(upcoming.stream().limit(5).toList()));
        return "dashboard";
    }
}
