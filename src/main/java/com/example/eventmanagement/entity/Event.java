package com.example.eventmanagement.entity;

import com.example.eventmanagement.enums.EventStatus;
import com.example.eventmanagement.enums.RegistrationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events", indexes = {
    @Index(name = "idx_events_status_start_date", columnList = "status, start_date"),
    @Index(name = "idx_events_venue_id", columnList = "venue_id")
})
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @OneToMany(mappedBy = "event", fetch = FetchType.LAZY)
    private List<TicketType> ticketTypes = new ArrayList<>();

    @OneToMany(mappedBy = "event", fetch = FetchType.LAZY)
    private List<Registration> registrations = new ArrayList<>();

    protected Event() {
        // Required by JPA.
    }

    public Event(String name, String description, LocalDateTime startDate,
                 LocalDateTime endDate, Integer capacity, Venue venue) {
        validateName(name);
        this.name = name.trim();
        this.description = description;
        this.venue = requireVenue(venue);
        this.capacity = capacity;
        setDates(startDate, endDate);
        validateCapacity();
        this.status = EventStatus.DRAFT;
    }

    public void updateDetails(String name, String description,
                              LocalDateTime startDate, LocalDateTime endDate,
                              Integer capacity, Venue venue) {
        if (status != EventStatus.DRAFT) {
            throw new IllegalStateException("Only draft events can be edited");
        }
        validateName(name);
        Venue newVenue = requireVenue(venue);
        validateCapacity(capacity, newVenue);
        this.name = name.trim();
        this.description = description;
        this.venue = newVenue;
        this.capacity = capacity;
        setDates(startDate, endDate);
    }

    public void publish() {
        if (status != EventStatus.DRAFT) {
            throw new IllegalStateException("Only draft events can be published");
        }
        if (ticketTypes.isEmpty()) {
            throw new IllegalStateException("At least one ticket type is required to publish an event");
        }
        validateCapacity();
        validateTicketTypeAllocation();
        validateDates(startDate, endDate);
        status = EventStatus.PUBLISHED;
    }

    public void cancel() {
        if (status != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Only published events can be cancelled");
        }
        status = EventStatus.CANCELLED;
    }

    public void complete() {
        if (status != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Only published events can be completed");
        }
        if (endDate.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("An event cannot be completed before its end date");
        }
        status = EventStatus.COMPLETED;
    }

    public boolean hasAvailableSeats(long activeRegistrationCount) {
        return activeRegistrationCount < capacity;
    }

    public Registration registerParticipant(Participant participant,
                                            TicketType ticketType,
                                            long activeRegistrationCount,
                                            long activeTicketTypeCount) {
        validateRegistrationAllowed();
        if (participant == null) {
            throw new IllegalArgumentException("Participant is required");
        }
        if (ticketType == null || ticketType.getEvent() != this) {
            throw new IllegalArgumentException("Ticket type does not belong to this event");
        }
        if (!hasAvailableSeats(activeRegistrationCount)) {
            throw new IllegalStateException("Event capacity exceeded");
        }
        if (!ticketType.hasAvailableTickets(activeTicketTypeCount)) {
            throw new IllegalStateException("No tickets available for this ticket type");
        }
        boolean alreadyRegistered = registrations.stream()
            .anyMatch(registration -> sameParticipant(participant, registration.getParticipant()));
        if (alreadyRegistered) {
            throw new IllegalStateException("Participant is already registered for this event");
        }

        Registration registration = new Registration(this, participant, ticketType);
        registrations.add(registration);
        participant.addRegistration(registration);
        return registration;
    }

    private void validateRegistrationAllowed() {
        if (status != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Event is not published");
        }
        if (!endDate.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Event has already ended");
        }
    }

    public void addTicketType(TicketType ticketType) {
        if (ticketType == null || ticketType.getEvent() != this) {
            throw new IllegalArgumentException("Ticket type must belong to this event");
        }
        if (status != EventStatus.DRAFT) {
            throw new IllegalStateException("Ticket types can only be added to draft events");
        }
        if (!ticketTypes.contains(ticketType)) {
            validateTicketTypeQuantity(ticketType, ticketType.getQuantity());
            ticketTypes.add(ticketType);
        }
    }

    public void validateTicketTypeQuantity(TicketType candidate, int candidateQuantity) {
        int allocatedByOtherTypes = ticketTypes.stream()
            .filter(existing -> existing != candidate)
            .mapToInt(TicketType::getQuantity)
            .sum();
        if (allocatedByOtherTypes + candidateQuantity > capacity) {
            throw new IllegalArgumentException(
                "Total ticket type quantity cannot exceed event capacity"
            );
        }
    }

    private void validateTicketTypeAllocation() {
        int totalQuantity = ticketTypes.stream()
            .mapToInt(TicketType::getQuantity)
            .sum();
        if (totalQuantity > capacity) {
            throw new IllegalStateException(
                "Total ticket type quantity cannot exceed event capacity"
            );
        }
    }

    private void validateCapacity() {
        validateCapacity(capacity, venue);
    }

    private static void validateCapacity(Integer capacity, Venue venue) {
        if (capacity == null || capacity <= 0) {
            throw new IllegalArgumentException("Event capacity must be positive");
        }
        if (venue == null) {
            throw new IllegalArgumentException("Venue is required");
        }
        if (capacity > venue.getCapacity()) {
            throw new IllegalArgumentException("Event capacity exceeds venue capacity");
        }
    }

    private void setDates(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
    }

    private static void validateDates(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be later than start date");
        }
    }

    private static boolean sameParticipant(Participant first, Participant second) {
        if (first == second) {
            return true;
        }
        if (first.getId() != null && second.getId() != null) {
            return first.getId().equals(second.getId());
        }
        return false;
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name must not be blank");
        }
    }

    private static Venue requireVenue(Venue venue) {
        if (venue == null) {
            throw new IllegalArgumentException("Venue is required");
        }
        return venue;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public Integer getCapacity() { return capacity; }
    public EventStatus getStatus() { return status; }
    public Venue getVenue() { return venue; }
    public List<TicketType> getTicketTypes() { return List.copyOf(ticketTypes); }
    public List<Registration> getRegistrations() { return List.copyOf(registrations); }
}
