package com.example.eventmanagement.controller;

import com.example.eventmanagement.dto.response.TicketCheckInResponse;
import com.example.eventmanagement.dto.response.TicketResponse;
import com.example.eventmanagement.service.TicketService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/{code}")
    public TicketResponse getByCode(@PathVariable String code) {
        return ticketService.getByCode(code);
    }

    @PostMapping("/{code}/check-in")
    public TicketCheckInResponse checkIn(@PathVariable String code) {
        return ticketService.checkIn(code);
    }
}
