package com.example.eventmanagement.entity;

import com.example.eventmanagement.enums.RegistrationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "registrations", uniqueConstraints = {
    @UniqueConstraint(name = "uk_registration_event_participant",
        columnNames = {"event_id", "participant_id"})
}, indexes = {
    @Index(name = "idx_registrations_event_status", columnList = "event_id, status"),
    @Index(name = "idx_registrations_ticket_type_status", columnList = "ticket_type_id, status")
})
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_type_id", nullable = false)
    private TicketType ticketType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RegistrationStatus status = RegistrationStatus.CREATED;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "price_at_registration", nullable = false, precision = 12, scale = 2)
    private BigDecimal priceAtRegistration;

    @OneToOne(mappedBy = "registration", fetch = FetchType.LAZY)
    private Ticket ticket;

    protected Registration() {
        // Required by JPA.
    }

    public Registration(Event event, Participant participant, TicketType ticketType) {
        if (event == null || participant == null || ticketType == null) {
            throw new IllegalArgumentException("Event, participant and ticket type are required");
        }
        if (ticketType.getEvent() != event) {
            throw new IllegalArgumentException("Ticket type does not belong to the event");
        }
        this.event = event;
        this.participant = participant;
        this.ticketType = ticketType;
        this.status = RegistrationStatus.CREATED;
        this.createdAt = LocalDateTime.now();
        this.priceAtRegistration = ticketType.getPrice();
    }

    public void confirm(Ticket ticket) {
        if (status != RegistrationStatus.CREATED) {
            throw new IllegalStateException("Only created registrations can be confirmed");
        }
        if (ticket == null || ticket.getRegistration() != this) {
            throw new IllegalArgumentException("Ticket must reference this registration");
        }
        this.ticket = ticket;
        this.status = RegistrationStatus.CONFIRMED;
    }

    public void cancel() {
        if (status != RegistrationStatus.CREATED && status != RegistrationStatus.CONFIRMED) {
            throw new IllegalStateException("Registration cannot be cancelled from status " + status);
        }
        this.status = RegistrationStatus.CANCELLED;
    }

    public void markAsAttended() {
        if (status != RegistrationStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed registrations can be marked as attended");
        }
        this.status = RegistrationStatus.ATTENDED;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public Participant getParticipant() { return participant; }
    public TicketType getTicketType() { return ticketType; }
    public RegistrationStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getPriceAtRegistration() { return priceAtRegistration; }
    public Ticket getTicket() { return ticket; }
}
