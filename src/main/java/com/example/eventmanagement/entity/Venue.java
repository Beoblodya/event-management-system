package com.example.eventmanagement.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venues")
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(nullable = false)
    private Integer capacity;

    @OneToMany(mappedBy = "venue", fetch = FetchType.LAZY)
    private List<Event> events = new ArrayList<>();

    protected Venue() {
        // Required by JPA.
    }

    public Venue(String name, String address, Integer capacity) {
        validate(name, address, capacity);
        this.name = name.trim();
        this.address = address.trim();
        this.capacity = capacity;
    }

    public void updateDetails(String name, String address, Integer capacity) {
        validate(name, address, capacity);
        if (events.stream().anyMatch(event -> event.getCapacity() > capacity)) {
            throw new IllegalArgumentException(
                "Venue capacity cannot be lower than the capacity of an existing event"
            );
        }
        this.name = name.trim();
        this.address = address.trim();
        this.capacity = capacity;
    }

    private static void validate(String name, String address, Integer capacity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Venue name must not be blank");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Venue address must not be blank");
        }
        if (capacity == null || capacity <= 0) {
            throw new IllegalArgumentException("Venue capacity must be positive");
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Integer getCapacity() { return capacity; }
    public List<Event> getEvents() { return List.copyOf(events); }
}
