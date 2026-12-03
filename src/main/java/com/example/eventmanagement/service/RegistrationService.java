package com.example.eventmanagement.service;

import com.example.eventmanagement.dto.request.CreateRegistrationRequest;
import com.example.eventmanagement.dto.response.RegistrationDetailsResponse;
import com.example.eventmanagement.dto.response.RegistrationResponse;
import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.entity.Participant;
import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.entity.Ticket;
import com.example.eventmanagement.entity.TicketType;
import com.example.eventmanagement.enums.EventStatus;
import com.example.eventmanagement.enums.RegistrationStatus;
import com.example.eventmanagement.exceptions.*;
import com.example.eventmanagement.repository.EventRepository;
import com.example.eventmanagement.repository.ParticipantRepository;
import com.example.eventmanagement.repository.RegistrationRepository;
import com.example.eventmanagement.repository.TicketRepository;
import com.example.eventmanagement.repository.TicketTypeRepository;
import com.example.eventmanagement.repository.specification.RegistrationSpecifications;
import com.example.eventmanagement.utils.TicketCodeGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistrationService {

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final RegistrationRepository registrationRepository;
    private final TicketRepository ticketRepository;
    private final TicketCodeGenerator ticketCodeGenerator;

    public RegistrationService(EventRepository eventRepository, ParticipantRepository participantRepository,
                               TicketTypeRepository ticketTypeRepository, RegistrationRepository registrationRepository,
                               TicketRepository ticketRepository, TicketCodeGenerator ticketCodeGenerator) {
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
        this.ticketTypeRepository = ticketTypeRepository;
        this.registrationRepository = registrationRepository;
        this.ticketRepository = ticketRepository;
        this.ticketCodeGenerator = ticketCodeGenerator;
    }

    @Transactional
    public RegistrationResponse register(Long eventId, CreateRegistrationRequest request) {
        Event event = eventRepository.findByIdForUpdate(eventId)
            .orElseThrow(() -> new EventNotFoundException(eventId));
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new EventNotPublishedException(eventId);
        }
        if (!event.getEndDate().isAfter(LocalDateTime.now())) {
            throw new InvalidEventStateException("Registration is closed because the event has ended");
        }

        Participant participant = participantRepository.findById(request.participantId())
            .orElseThrow(() -> new ParticipantNotFoundException(request.participantId()));
        TicketType ticketType = ticketTypeRepository.findByIdForUpdate(request.ticketTypeId())
            .orElseThrow(() -> new TicketTypeNotFoundException(request.ticketTypeId()));
        if (!ticketType.getEvent().getId().equals(eventId)) {
            throw new InvalidEventStateException("Ticket type does not belong to the requested event");
        }
        if (registrationRepository.existsByEvent_IdAndParticipant_Id(eventId, participant.getId())) {
            throw new DuplicateRegistrationException(eventId, participant.getId());
        }

        long eventActiveCount = registrationRepository.countByEvent_IdAndStatusNot(
            eventId, RegistrationStatus.CANCELLED);
        if (!event.hasAvailableSeats(eventActiveCount)) {
            throw new EventCapacityExceededException(eventId);
        }

        long ticketTypeActiveCount = registrationRepository.countByTicketType_IdAndStatusNot(
            ticketType.getId(), RegistrationStatus.CANCELLED);
        if (!ticketType.hasAvailableTickets(ticketTypeActiveCount)) {
            throw new EventCapacityExceededException("No tickets remain for ticket type " + ticketType.getId());
        }

        Registration registration;
        try {
            registration = event.registerParticipant(participant, ticketType,
                eventActiveCount, ticketTypeActiveCount);
            registrationRepository.saveAndFlush(registration);
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateRegistrationException(eventId, participant.getId());
        }

        String code = ticketCodeGenerator.generate(eventId, registration.getId());
        Ticket ticket = ticketRepository.saveAndFlush(new Ticket(code, registration));
        registration.confirm(ticket);
        registrationRepository.save(registration);

        return new RegistrationResponse(registration.getId(), eventId, ticket.getCode(), registration.getStatus());
    }

    @Transactional(readOnly = true)
    public RegistrationDetailsResponse getById(Long id) {
        Registration registration = registrationRepository.findWithDetailsById(id)
            .orElseThrow(() -> new RegistrationNotFoundException(id));
        return toDetailsResponse(registration);
    }

    @Transactional(readOnly = true)
    public List<RegistrationDetailsResponse> findAll(Long eventId, Long participantId, RegistrationStatus status) {
        return registrationRepository.findAll(
                RegistrationSpecifications.withFilters(eventId, participantId, status),
                Sort.by(Sort.Direction.DESC, "createdAt"))
            .stream().map(RegistrationService::toDetailsResponse).toList();
    }

    @Transactional
    public RegistrationDetailsResponse cancel(Long id) {
        Registration registration = registrationRepository.findWithDetailsById(id)
            .orElseThrow(() -> new RegistrationNotFoundException(id));
        try {
            registration.cancel();
        } catch (IllegalStateException ex) {
            throw new InvalidEventStateException(ex.getMessage());
        }
        return toDetailsResponse(registration);
    }

    private static RegistrationDetailsResponse toDetailsResponse(Registration registration) {
        return new RegistrationDetailsResponse(
            registration.getId(), registration.getEvent().getId(), registration.getEvent().getName(),
            registration.getParticipant().getId(), registration.getParticipant().getName(),
            registration.getParticipant().getEmail(), registration.getTicketType().getId(),
            registration.getTicketType().getName(), registration.getStatus(),
            registration.getPriceAtRegistration(), registration.getCreatedAt(),
            registration.getTicket() == null ? null : registration.getTicket().getCode()
        );
    }
}
