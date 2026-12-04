package com.example.eventmanagement.service;

import com.example.eventmanagement.dto.request.CreateEventRequest;
import com.example.eventmanagement.dto.request.CreateTicketTypeRequest;
import com.example.eventmanagement.dto.request.UpdateEventRequest;
import com.example.eventmanagement.dto.response.EventResponse;
import com.example.eventmanagement.dto.response.TicketTypeResponse;
import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.entity.TicketType;
import com.example.eventmanagement.entity.Venue;
import com.example.eventmanagement.enums.EventStatus;
import com.example.eventmanagement.exceptions.EventNotFoundException;
import com.example.eventmanagement.exceptions.InvalidEventStateException;
import com.example.eventmanagement.exceptions.TicketTypeNotFoundException;
import com.example.eventmanagement.exceptions.VenueNotFoundException;
import com.example.eventmanagement.repository.EventRepository;
import com.example.eventmanagement.repository.TicketTypeRepository;
import com.example.eventmanagement.repository.VenueRepository;
import com.example.eventmanagement.repository.specification.EventSpecifications;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final TicketTypeRepository ticketTypeRepository;

    public EventService(EventRepository eventRepository, VenueRepository venueRepository,
                        TicketTypeRepository ticketTypeRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.ticketTypeRepository = ticketTypeRepository;
    }

    @Transactional
    public EventResponse create(CreateEventRequest request) {
        Venue venue = venueRepository.findById(request.venueId())
            .orElseThrow(() -> new VenueNotFoundException(request.venueId()));
        Event event = new Event(request.name(), request.description(), request.startDate(),
            request.endDate(), request.capacity(), venue);
        event = eventRepository.save(event);
        return toResponse(event);
    }

    @Transactional
    public EventResponse update(Long id, UpdateEventRequest request) {
        Event event = eventRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new EventNotFoundException(id));
        Venue venue = venueRepository.findById(request.venueId())
            .orElseThrow(() -> new VenueNotFoundException(request.venueId()));
        try {
            event.updateDetails(request.name(), request.description(), request.startDate(),
                request.endDate(), request.capacity(), venue);
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
        return toResponse(event);
    }

    @Transactional(readOnly = true)
    public EventResponse getById(Long id) {
        Event event = eventRepository.findWithVenueAndTicketTypesById(id)
            .orElseThrow(() -> new EventNotFoundException(id));
        return toResponse(event);
    }

    @Transactional
    public void delete(Long id) {
        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EventNotFoundException(id));

        try {
            eventRepository.delete(event);
            eventRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidEventStateException(
                    "Cannot delete event because it has related registrations or tickets"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll(String name, LocalDateTime dateFrom, LocalDateTime dateTo,
                                       EventStatus status, Long venueId) {
        if (dateFrom != null && dateTo != null && dateTo.isBefore(dateFrom)) {
            throw new IllegalArgumentException("dateTo must not be before dateFrom");
        }
        return eventRepository.findAll(
                EventSpecifications.withFilters(name, dateFrom, dateTo, status, venueId),
                Sort.by(Sort.Direction.ASC, "startDate"))
            .stream().map(EventService::toResponse).toList();
    }

    @Transactional
    public EventResponse publish(Long id) {
        Event event = getLockedEvent(id);
        try {
            event.publish();
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
        return toResponse(event);
    }

    @Transactional
    public EventResponse cancel(Long id) {
        Event event = getLockedEvent(id);
        try {
            event.cancel();
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
        return toResponse(event);
    }

    @Transactional
    public EventResponse complete(Long id) {
        Event event = getLockedEvent(id);
        try {
            event.complete();
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
        return toResponse(event);
    }

    @Transactional
    public TicketTypeResponse addTicketType(Long eventId, CreateTicketTypeRequest request) {
        Event event = getLockedEvent(eventId);
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new InvalidEventStateException("Ticket types can only be added to draft events");
        }
        try {
            TicketType ticketType = new TicketType(request.name(), request.price(), request.quantity(), event);
            ticketType = ticketTypeRepository.saveAndFlush(ticketType);
            return toTicketTypeResponse(ticketType);
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
    }

    @Transactional
    public TicketTypeResponse updateTicketType(Long ticketTypeId, CreateTicketTypeRequest request) {
        TicketType ticketType = ticketTypeRepository.findByIdForUpdate(ticketTypeId)
            .orElseThrow(() -> new TicketTypeNotFoundException(ticketTypeId));
        try {
            ticketType.updateDetails(request.name(), request.price(), request.quantity());
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
        return toTicketTypeResponse(ticketType);
    }

    private Event getLockedEvent(Long id) {
        return eventRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new EventNotFoundException(id));
    }

    private static EventResponse toResponse(Event event) {
        List<TicketTypeResponse> ticketTypes = event.getTicketTypes().stream()
            .map(EventService::toTicketTypeResponse).toList();
        return new EventResponse(event.getId(), event.getName(), event.getDescription(),
            event.getStartDate(), event.getEndDate(), event.getCapacity(), event.getStatus(),
            event.getVenue().getId(), event.getVenue().getName(), ticketTypes);
    }

    private static TicketTypeResponse toTicketTypeResponse(TicketType ticketType) {
        return new TicketTypeResponse(ticketType.getId(), ticketType.getEvent().getId(),
            ticketType.getName(), ticketType.getPrice(), ticketType.getQuantity());
    }
}
