package com.example.eventmanagement.controller;

import com.example.eventmanagement.dto.request.CreateRegistrationRequest;
import com.example.eventmanagement.dto.response.RegistrationDetailsResponse;
import com.example.eventmanagement.dto.response.RegistrationResponse;
import com.example.eventmanagement.enums.RegistrationStatus;
import com.example.eventmanagement.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    //Register
    @PostMapping("/api/events/{eventId}/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(
            @PathVariable Long eventId,
            @Valid @RequestBody CreateRegistrationRequest request) {
        return registrationService.register(eventId, request);
    }

    //Get registration by id
    @GetMapping("/api/registrations/{id}")
    public RegistrationDetailsResponse getById(@PathVariable Long id) {
        return registrationService.getById(id);
    }

    //Get all registrations
    @GetMapping("/api/registrations")
    public List<RegistrationDetailsResponse> findAll(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) Long participantId,
            @RequestParam(required = false) RegistrationStatus status) {
        return registrationService.findAll(eventId, participantId, status);
    }

    //Cancel registration
    @PostMapping("/api/registrations/{id}/cancel")
    public RegistrationDetailsResponse cancel(@PathVariable Long id) {
        return registrationService.cancel(id);
    }
}
