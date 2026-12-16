package com.example.mediconnect;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    @ManyToOne
    private Doctor doctor;
    private LocalDate appointmentDate;
    private String slot;
    private String status;

    protected Appointment() {}

    public Appointment(Long patientId, Doctor doctor, LocalDate appointmentDate, String slot, String status) {
        this.patientId = patientId;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.slot = slot;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getPatientId() { return patientId; }
    public Doctor getDoctor() { return doctor; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public String getSlot() { return slot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
