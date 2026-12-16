package com.example.mediconnect;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AppointmentController {
    private static final List<String> SLOTS = List.of("10:00", "11:00", "12:00", "15:00", "16:00");
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final ViewService views;

    public AppointmentController(DoctorRepository doctors, AppointmentRepository appointments, ViewService views) {
        this.doctors = doctors;
        this.appointments = appointments;
        this.views = views;
    }

    private void fillForm(Model model) {
        model.addAttribute("doctors", doctors.findAll());
        model.addAttribute("slots", SLOTS);
        model.addAttribute("today", LocalDate.now().toString());
    }

    @GetMapping("/appointments/book")
    public String bookPage(Model model) {
        fillForm(model);
        return "book";
    }

    @PostMapping("/appointments/book")
    public String book(@RequestParam Long doctorId, @RequestParam String date,
                       @RequestParam String slot, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        LocalDate day;
        try {
            day = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            fillForm(model);
            model.addAttribute("error", "Please choose a valid date.");
            return "book";
        }
        Doctor doctor = doctors.findById(doctorId).orElse(null);
        if (doctor == null || !SLOTS.contains(slot) || day.isBefore(LocalDate.now())) {
            fillForm(model);
            model.addAttribute("error", "Please choose a doctor, a future date and a valid time.");
            return "book";
        }
        if (appointments.existsByDoctorIdAndAppointmentDateAndSlotAndStatusNot(doctorId, day, slot, "CANCELLED")) {
            fillForm(model);
            model.addAttribute("error", "That slot is already booked. Please pick another.");
            return "book";
        }
        try {
            appointments.save(new Appointment(userId, doctor, day, slot, "PENDING"));
        } catch (DataIntegrityViolationException e) {
            fillForm(model);
            model.addAttribute("error", "That slot was just taken. Please pick another.");
            return "book";
        }
        return "redirect:/appointments?booked=1";
    }

    @GetMapping("/appointments")
    public String myAppointments(HttpSession session, Model model,
                                 @RequestParam(required = false) String booked) {
        Long userId = (Long) session.getAttribute("userId");
        model.addAttribute("list",
                views.rows(appointments.findByPatientIdOrderByAppointmentDateAscSlotAsc(userId)));
        model.addAttribute("booked", booked != null);
        return "appointments";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Appointment a = appointments.findById(id).orElse(null);
        if (a != null && a.getPatientId().equals(userId)
                && ("PENDING".equals(a.getStatus()) || "APPROVED".equals(a.getStatus()))) {
            a.setStatus("CANCELLED");
            appointments.save(a);
        }
        return "redirect:/appointments";
    }
}
