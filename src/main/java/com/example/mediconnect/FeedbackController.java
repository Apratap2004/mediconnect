package com.example.mediconnect;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class FeedbackController {
    private final AppointmentRepository appointments;
    private final FeedbackRepository feedback;
    private final ViewService views;

    public FeedbackController(AppointmentRepository appointments, FeedbackRepository feedback, ViewService views) {
        this.appointments = appointments;
        this.feedback = feedback;
        this.views = views;
    }

    private void fill(Model model, Long patientId) {
        List<Appointment> eligible = appointments.findByPatientIdOrderByAppointmentDateAscSlotAsc(patientId).stream()
                .filter(a -> "COMPLETED".equals(a.getStatus()) && !feedback.existsByAppointmentId(a.getId()))
                .toList();
        model.addAttribute("eligible", views.rows(eligible));
        model.addAttribute("mine", feedback.findByPatientIdOrderByIdDesc(patientId));
    }

    @GetMapping("/feedback")
    public String page(HttpSession session, Model model, @RequestParam(required = false) String thanks) {
        fill(model, (Long) session.getAttribute("userId"));
        model.addAttribute("thanks", thanks != null);
        return "feedback";
    }

    @PostMapping("/feedback")
    public String submit(@RequestParam Long appointmentId, @RequestParam String rating,
                         @RequestParam(defaultValue = "") String comments,
                         HttpSession session, Model model) {
        Long patientId = (Long) session.getAttribute("userId");
        comments = comments.trim();
        int stars;
        try {
            stars = Integer.parseInt(rating);
        } catch (NumberFormatException e) {
            stars = 0;
        }
        Appointment a = appointments.findById(appointmentId).orElse(null);
        String error = null;
        if (a == null || !a.getPatientId().equals(patientId) || !"COMPLETED".equals(a.getStatus())) {
            error = "You can review only your completed appointments.";
        } else if (feedback.existsByAppointmentId(appointmentId)) {
            error = "You have already reviewed this visit.";
        } else if (stars < 1 || stars > 5) {
            error = "Please choose a rating from 1 to 5.";
        } else if (comments.length() > 500) {
            error = "Comments must be 500 characters or fewer.";
        }
        if (error == null) {
            try {
                feedback.save(new Feedback(appointmentId, patientId, a.getDoctor(), stars, comments, LocalDate.now()));
            } catch (DataIntegrityViolationException e) {
                error = "You have already reviewed this visit.";
            }
        }
        if (error != null) {
            fill(model, patientId);
            model.addAttribute("error", error);
            return "feedback";
        }
        return "redirect:/feedback?thanks=1";
    }
}
