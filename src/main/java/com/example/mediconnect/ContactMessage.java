package com.example.mediconnect;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "contact_messages")
public class ContactMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String subject;
    @Column(length = 2000)
    private String message;
    private LocalDate createdOn;

    protected ContactMessage() {}

    public ContactMessage(String name, String email, String subject, String message, LocalDate createdOn) {
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.createdOn = createdOn;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public LocalDate getCreatedOn() { return createdOn; }
}
