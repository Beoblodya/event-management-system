
package com.example.eventmanagement.controller;

import com.example.eventmanagement.dto.response.EventStatisticsResponse;
import com.example.eventmanagement.service.EventStatisticsService;
import com.example.eventmanagement.dto.request.CreateEventRequest;
import com.example.eventmanagement.dto.request.UpdateEventRequest;
import com.example.eventmanagement.dto.response.EventResponse;
import com.example.eventmanagement.enums.EventStatus;
import com.example.eventmanagement.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.eventmanagement.dto.request.CreateTicketTypeRequest;
import com.example.eventmanagement.dto.response.TicketTypeResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final EventStatisticsService eventStatisticsService;

    public EventController(
            EventService eventService,
            EventStatisticsService eventStatisticsService) {
        this.eventService = eventService;
        this.eventStatisticsService = eventStatisticsService;
    }

    // Get all events with optional filters
    @GetMapping
    public List<EventResponse> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateTo,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) Long venueId) {

        return eventService.findAll(name, dateFrom, dateTo, status, venueId);
    }

    // Get event by ID
    @GetMapping("/{id}")
    public EventResponse getById(@PathVariable Long id) {
        return eventService.getById(id);
    }

    @GetMapping("/{id}/statistics")
    public EventStatisticsResponse getStatistics(@PathVariable Long id) {
        return eventStatisticsService.getStatistics(id);
    }

    // Create event
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@Valid @RequestBody CreateEventRequest request) {
        return eventService.create(request);
    }

    // Update event
    @PutMapping("/{id}")
    public EventResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEventRequest request) {

        return eventService.update(id, request);
    }

    // Publish event
    @PostMapping("/{id}/publish")
    public EventResponse publish(@PathVariable Long id) {
        return eventService.publish(id);
    }

    // Cancel event
    @PostMapping("/{id}/cancel")
    public EventResponse cancel(@PathVariable Long id) {
        return eventService.cancel(id);
    }

    // Complete event
    @PostMapping("/{id}/complete")
    public EventResponse complete(@PathVariable Long id) { return eventService.complete(id); }

    // Add ticket type to event
    @PostMapping("/{id}/ticket-types")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketTypeResponse addTicketType(
            @PathVariable Long id,
            @Valid @RequestBody CreateTicketTypeRequest request) {
        return eventService.addTicketType(id, request);
    }

    // Delete event
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        eventService.delete(id);
    }
}
