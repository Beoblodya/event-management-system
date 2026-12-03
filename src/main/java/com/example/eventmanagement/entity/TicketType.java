package com.example.eventmanagement.entity;

import jakarta.persistence.*;
import com.example.eventmanagement.enums.EventStatus;

import java.math.BigDecimal;

@Entity
@Table(name = "ticket_types", uniqueConstraints = {
    @UniqueConstraint(name = "uk_ticket_types_event_name", columnNames = {"event_id", "name"})
})
public class TicketType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    protected TicketType() {
        // Required by JPA.
    }

    public TicketType(String name, BigDecimal price, Integer quantity, Event event) {
        validate(name, price, quantity);
        if (event == null) {
            throw new IllegalArgumentException("Event is required");
        }
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new IllegalStateException("Ticket types can only be added to draft events");
        }
        this.name = name.trim();
        this.price = price;
        this.quantity = quantity;
        this.event = event;
        event.addTicketType(this);
    }

    public void updateDetails(String name, BigDecimal price, Integer quantity) {
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new IllegalStateException("Ticket types can only be changed for draft events");
        }
        validate(name, price, quantity);
        event.validateTicketTypeQuantity(this, quantity);
        this.name = name.trim();
        this.price = price;
        this.quantity = quantity;
    }

    public boolean hasAvailableTickets(long activeTicketCount) {
        return activeTicketCount < quantity;
    }

    private static void validate(String name, BigDecimal price, Integer quantity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ticket type name must not be blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ticket price must be zero or positive");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Ticket quantity must be positive");
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public Integer getQuantity() { return quantity; }
    public Event getEvent() { return event; }
}
