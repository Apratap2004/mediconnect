package com.example.mediconnect;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DoctorController {
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final MedicalRecordRepository records;
    private final UserRepository users;
    private final ViewService views;

    public DoctorController(DoctorRepository doctors, AppointmentRepository appointments,
                            MedicalRecordRepository records, UserRepository users, ViewService views) {
        this.doctors = doctors;
        this.appointments = appointments;
        this.records = records;
        this.users = users;
        this.views = views;
    }

    private Doctor currentDoctor(HttpSession session) {
        Long uid = (Long) session.getAttribute("userId");
        return uid == null ? null : doctors.findByUserId(uid).orElse(null);
    }

    /** A doctor may only see records of patients who have an active appointment with them. */
    private boolean mayView(Doctor d, Long patientId) {
        return d != null && appointments.existsByDoctorIdAndPatientIdAndStatusNot(d.getId(), patientId, "CANCELLED");
    }

    @GetMapping("/doctor")
    public String schedule(HttpSession session, Model model) {
        Doctor d = currentDoctor(session);
        if (d == null) {
            model.addAttribute("doctor", null);
            return "doctor";
        }
        List<Appointment> list = appointments.findByDoctorIdOrderByAppointmentDateAscSlotAsc(d.getId());
        LocalDate today = LocalDate.now();
        model.addAttribute("doctor", d);
        model.addAttribute("list", views.rows(list));
        model.addAttribute("todayCount", list.stream()
                .filter(a -> a.getAppointmentDate().equals(today) && !"CANCELLED".equals(a.getStatus())).count());
        model.addAttribute("pendingCount", list.stream().filter(a -> "PENDING".equals(a.getStatus())).count());
        model.addAttribute("completedCount", list.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count());
        return "doctor";
    }

    @PostMapping("/doctor/appointments/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status, HttpSession session) {
        Doctor d = currentDoctor(session);
        Appointment a = appointments.findById(id).orElse(null);
        if (d != null && a != null && a.getDoctor().getId().equals(d.getId())
                && Views.nextActions(a.getStatus()).contains(status)) {
            a.setStatus(status);
            appointments.save(a);
        }
        return "redirect:/doctor";
    }

    @GetMapping("/doctor/patients/{patientId}/records")
    public String patientRecords(@PathVariable Long patientId, HttpSession session, Model model) {
        if (!mayView(currentDoctor(session), patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String name = users.findById(patientId).map(User::getFullName).orElse("Patient");
        model.addAttribute("patientName", name);
        model.addAttribute("list", records.findByPatientIdOrderByIdDesc(patientId));
        return "doctor-records";
    }

    @GetMapping("/doctor/records/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id, HttpSession session) {
        MedicalRecord r = records.findById(id).orElse(null);
        if (r == null || !mayView(currentDoctor(session), r.getPatientId())) {
            return ResponseEntity.<byte[]>notFound().build();
        }
        return FileTypes.download(r);
    }
}
