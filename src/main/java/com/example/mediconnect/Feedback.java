package com.example.mediconnect;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "feedback")
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private Long appointmentId;
    private Long patientId;
    @ManyToOne
    private Doctor doctor;
    private int rating;
    @Column(length = 500)
    private String comments;
    private LocalDate createdOn;

    protected Feedback() {}

    public Feedback(Long appointmentId, Long patientId, Doctor doctor, int rating,
                    String comments, LocalDate createdOn) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctor = doctor;
        this.rating = rating;
        this.comments = comments;
        this.createdOn = createdOn;
    }

    public Long getId() { return id; }
    public Long getAppointmentId() { return appointmentId; }
    public Long getPatientId() { return patientId; }
    public Doctor getDoctor() { return doctor; }
    public int getRating() { return rating; }
    public String getComments() { return comments; }
    public LocalDate getCreatedOn() { return createdOn; }
}
