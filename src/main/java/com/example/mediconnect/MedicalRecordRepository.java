package com.example.mediconnect;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<RecordSummary> findByPatientIdOrderByIdDesc(Long patientId);

    long countByPatientId(Long patientId);
}
