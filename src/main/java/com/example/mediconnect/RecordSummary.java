package com.example.mediconnect;

import java.time.LocalDate;

/** A record without the file bytes, so lists stay fast. */
public interface RecordSummary {
    Long getId();
    String getDescription();
    String getFileName();
    Long getFileSize();
    LocalDate getUploadedOn();
}
