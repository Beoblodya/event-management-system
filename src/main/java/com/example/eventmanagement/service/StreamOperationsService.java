package com.example.eventmanagement.service;

import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.entity.Ticket;
import com.example.eventmanagement.enums.EventStatus;
import com.example.eventmanagement.enums.RegistrationStatus;
import com.example.eventmanagement.repository.EventRepository;
import com.example.eventmanagement.repository.RegistrationRepository;
import com.example.eventmanagement.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Educational examples of Java Stream API and Optional over data loaded by JPA.
 * For very large tables, use database-side filtering/aggregation instead of loading all rows.
 */
@Service
@Transactional(readOnly = true)
public class StreamOperationsService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final TicketRepository ticketRepository;

    public StreamOperationsService(
        EventRepository eventRepository,
        RegistrationRepository registrationRepository,
        TicketRepository ticketRepository
    ) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.ticketRepository = ticketRepository;
    }

    /** Stream API: filter published future events and sort them by start date. */
    public List<Event> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();
        return eventRepository.findAll().stream()
            .filter(event -> event.getStatus() == EventStatus.PUBLISHED)
            .filter(event -> event.getStartDate().isAfter(now))
            .sorted(Comparator.comparing(Event::getStartDate))
            .toList();
    }

    /** Stream API: combine optional date and venue filters, then sort by start date. */
    public List<Event> filterEvents(
        LocalDateTime dateFrom,
        LocalDateTime dateTo,
        Long venueId
    ) {
        return eventRepository.findAll().stream()
            .filter(event -> dateFrom == null || !event.getStartDate().isBefore(dateFrom))
            .filter(event -> dateTo == null || !event.getStartDate().isAfter(dateTo))
            .filter(event -> venueId == null || event.getVenue().getId().equals(venueId))
            .sorted(Comparator.comparing(Event::getStartDate))
            .toList();
    }

    /** Optional: absence is represented explicitly instead of returning null. */
    public Optional<Ticket> findTicket(String code) {
        return ticketRepository.findByCode(code);
    }

    /** Stream API + grouping/aggregation: number of registrations per status. */
    public Map<RegistrationStatus, Long> groupRegistrationsByStatus() {
        return registrationRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                Registration::getStatus,
                Collectors.counting()
            ));
    }

    /** Stream API + grouping/aggregation: number of registrations per event ID. */
    public Map<Long, Long> groupRegistrationsByEvent() {
        return registrationRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                registration -> registration.getEvent().getId(),
                Collectors.counting()
            ));
    }

    /** Count distinct participants registered for one event. */
    public long countUniqueParticipants(Long eventId) {
        return registrationRepository.findAllByEvent_IdOrderByCreatedAtDesc(eventId).stream()
            .map(registration -> registration.getParticipant().getId())
            .distinct()
            .count();
    }

    /** Sum ticket prices for confirmed and attended registrations; cancelled/created are excluded. */
    public BigDecimal calculateRevenue(Long eventId) {
        return registrationRepository.findAllByEvent_IdOrderByCreatedAtDesc(eventId).stream()
            .filter(registration -> registration.getStatus() == RegistrationStatus.CONFIRMED
                || registration.getStatus() == RegistrationStatus.ATTENDED)
            .map(Registration::getPriceAtRegistration)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
