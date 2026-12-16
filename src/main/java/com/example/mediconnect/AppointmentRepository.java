package com.example.mediconnect;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByAppointmentDateAscSlotAsc(Long patientId);

    List<Appointment> findByDoctorIdOrderByAppointmentDateAscSlotAsc(Long doctorId);

    List<Appointment> findAllByOrderByAppointmentDateDescSlotAsc();

    boolean existsByDoctorIdAndAppointmentDateAndSlotAndStatusNot(
            Long doctorId, LocalDate appointmentDate, String slot, String status);

    boolean existsByDoctorIdAndPatientIdAndStatusNot(Long doctorId, Long patientId, String status);

    long countByStatus(String status);
}
