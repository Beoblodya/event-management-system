package com.example.eventmanagement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String code;

    @Column(nullable = false)
    private boolean used = false;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false, unique = true)
    private Registration registration;

    protected Ticket() {
        // Required by JPA.
    }

    public Ticket(String code, Registration registration) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Ticket code must not be blank");
        }
        if (registration == null) {
            throw new IllegalArgumentException("Registration is required");
        }
        this.code = code.trim();
        this.registration = registration;
        this.used = false;
        this.issuedAt = LocalDateTime.now();
    }

    public void checkIn() {
        if (used) {
            throw new IllegalStateException("Ticket has already been used");
        }
        if (registration.getStatus() != com.example.eventmanagement.enums.RegistrationStatus.CONFIRMED) {
            throw new IllegalStateException("Only tickets for confirmed registrations can be used");
        }
        if (registration.getEvent().getStatus() == com.example.eventmanagement.enums.EventStatus.CANCELLED) {
            throw new IllegalStateException("Tickets for cancelled events cannot be used");
        }
        registration.markAsAttended();
        this.used = true;
        this.usedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public boolean isUsed() { return used; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public LocalDateTime getUsedAt() { return usedAt; }
    public Registration getRegistration() { return registration; }
}
