package com.example.mediconnect;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    boolean existsByAppointmentId(Long appointmentId);

    List<Feedback> findByPatientIdOrderByIdDesc(Long patientId);

    List<Feedback> findAllByOrderByIdDesc();
}
