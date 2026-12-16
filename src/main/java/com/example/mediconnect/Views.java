package com.example.mediconnect;

import java.time.LocalDate;
import java.util.List;

public final class Views {
    private Views() {}

    /** Allowed next steps for an appointment (simple state machine). */
    public static List<String> nextActions(String status) {
        if ("PENDING".equals(status)) return List.of("APPROVED", "CANCELLED");
        if ("APPROVED".equals(status)) return List.of("COMPLETED", "CANCELLED");
        return List.of();
    }

    public static class AppointmentRow {
        private final Appointment a;
        private final String patientName;

        public AppointmentRow(Appointment a, String patientName) {
            this.a = a;
            this.patientName = patientName;
        }

        public Long getId() { return a.getId(); }
        public Long getPatientId() { return a.getPatientId(); }
        public String getPatientName() { return patientName; }
        public String getDoctorName() { return a.getDoctor().getName(); }
        public String getSpecialization() { return a.getDoctor().getSpecialization(); }
        public LocalDate getDate() { return a.getAppointmentDate(); }
        public String getSlot() { return a.getSlot(); }
        public String getStatus() { return a.getStatus(); }
        public boolean isCancellable() { return "PENDING".equals(a.getStatus()) || "APPROVED".equals(a.getStatus()); }
        public List<String> getNextActions() { return nextActions(a.getStatus()); }

        public String getBadgeClass() {
            String s = a.getStatus();
            if ("PENDING".equals(s)) return "bg-warning text-dark";
            if ("APPROVED".equals(s)) return "bg-info text-dark";
            if ("COMPLETED".equals(s)) return "bg-success";
            if ("CANCELLED".equals(s)) return "bg-secondary";
            return "bg-light text-dark";
        }
    }
}
