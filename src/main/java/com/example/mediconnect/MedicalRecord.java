package com.example.mediconnect;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    private String description;
    private String fileName;
    private String contentType;
    private long fileSize;
    private LocalDate uploadedOn;
    @Column(columnDefinition = "bytea")
    private byte[] data;

    protected MedicalRecord() {}

    public MedicalRecord(Long patientId, String description, String fileName, String contentType,
                         long fileSize, LocalDate uploadedOn, byte[] data) {
        this.patientId = patientId;
        this.description = description;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.uploadedOn = uploadedOn;
        this.data = data;
    }

    public Long getId() { return id; }
    public Long getPatientId() { return patientId; }
    public String getDescription() { return description; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public long getFileSize() { return fileSize; }
    public LocalDate getUploadedOn() { return uploadedOn; }
    public byte[] getData() { return data; }
}
