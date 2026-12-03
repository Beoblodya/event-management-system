package com.example.eventmanagement.service;

import com.example.eventmanagement.dto.response.TicketCheckInResponse;
import com.example.eventmanagement.dto.response.TicketResponse;
import com.example.eventmanagement.entity.Ticket;
import com.example.eventmanagement.exceptions.InvalidEventStateException;
import com.example.eventmanagement.exceptions.TicketAlreadyUsedException;
import com.example.eventmanagement.exceptions.TicketNotFoundException;
import com.example.eventmanagement.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public TicketResponse getByCode(String code) {
        Ticket ticket = ticketRepository.findByCode(code)
            .orElseThrow(() -> new TicketNotFoundException(code));
        return toResponse(ticket);
    }

    @Transactional
    public TicketCheckInResponse checkIn(String code) {
        Ticket ticket = ticketRepository.findByCodeForUpdate(code)
            .orElseThrow(() -> new TicketNotFoundException(code));
        if (ticket.isUsed()) {
            throw new TicketAlreadyUsedException(code);
        }
        try {
            ticket.checkIn();
        } catch (IllegalStateException ex) {
            if (ticket.isUsed()) {
                throw new TicketAlreadyUsedException(code);
            }
            throw new InvalidEventStateException(ex.getMessage());
        }
        return new TicketCheckInResponse(true, "Ticket successfully checked in", toResponse(ticket));
    }

    private static TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getCode(), ticket.isUsed(),
            ticket.getIssuedAt(), ticket.getUsedAt(), ticket.getRegistration().getId(),
            ticket.getRegistration().getEvent().getId());
    }
}
