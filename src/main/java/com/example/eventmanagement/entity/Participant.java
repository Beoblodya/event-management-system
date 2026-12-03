package com.example.eventmanagement.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "participants")
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 320)
    private String email;

    @OneToMany(mappedBy = "participant", fetch = FetchType.LAZY)
    private List<Registration> registrations = new ArrayList<>();

    protected Participant() {
        // Required by JPA.
    }

    public Participant(String name, String email) {
        updateDetails(name, email);
    }

    public void updateDetails(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Participant name must not be blank");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Participant email is invalid");
        }
        this.name = name.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    void addRegistration(Registration registration) {
        if (registration != null && !registrations.contains(registration)) {
            registrations.add(registration);
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<Registration> getRegistrations() { return List.copyOf(registrations); }
}
