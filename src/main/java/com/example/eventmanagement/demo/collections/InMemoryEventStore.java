package com.example.eventmanagement.demo.collections;

import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.entity.Participant;
import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.entity.Ticket;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Temporary in-memory storage used only when the `collections-demo` profile is active.
 * The default application profile uses PostgreSQL and Spring Data JPA repositories.
 */
@Component
@Profile("collections-demo")
public class InMemoryEventStore {

    private final List<Event> events = new ArrayList<>();
    private final Set<String> participantEmails = new HashSet<>();
    private final Map<String, Participant> participantsByEmail = new HashMap<>();
    private final Map<Long, Registration> registrations = new HashMap<>();
    private final List<Ticket> tickets = new ArrayList<>();
    private final AtomicLong registrationKeySequence = new AtomicLong(1);

    public synchronized void saveEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event is required");
        }
        events.add(event);
    }

    public synchronized List<Event> findAllEvents() {
        return List.copyOf(events);
    }

    /** Returns false if the email has already been stored. */
    public synchronized boolean saveParticipant(Participant participant) {
        if (participant == null) {
            throw new IllegalArgumentException("Participant is required");
        }
        String normalizedEmail = participant.getEmail().trim().toLowerCase(Locale.ROOT);
        if (!participantEmails.add(normalizedEmail)) {
            return false;
        }
        participantsByEmail.put(normalizedEmail, participant);
        return true;
    }

    public synchronized Optional<Participant> findParticipantByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(participantsByEmail.get(email.trim().toLowerCase(Locale.ROOT)));
    }

    /** The returned key is an in-memory key; it is not a JPA-generated database ID. */
    public synchronized long saveRegistration(Registration registration) {
        if (registration == null) {
            throw new IllegalArgumentException("Registration is required");
        }
        long key = registrationKeySequence.getAndIncrement();
        registrations.put(key, registration);
        return key;
    }

    public synchronized Optional<Registration> findRegistration(Long key) {
        return Optional.ofNullable(registrations.get(key));
    }

    public synchronized void saveTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket is required");
        }
        tickets.add(ticket);
    }

    public synchronized List<Ticket> findAllTickets() {
        return List.copyOf(tickets);
    }

    public synchronized Map<Long, Registration> registrationsSnapshot() {
        return Map.copyOf(registrations);
    }
}
