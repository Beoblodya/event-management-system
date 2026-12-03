
package com.example.eventmanagement.controller;

import com.example.eventmanagement.dto.request.CreateParticipantRequest;
import com.example.eventmanagement.dto.response.ParticipantResponse;
import com.example.eventmanagement.service.ParticipantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/participants")
public class ParticipantController {

    private final ParticipantService participantService;

    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    //Create participant
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipantResponse create(
            @Valid @RequestBody CreateParticipantRequest request) {
        return participantService.create(request);
    }

    //Get participant by id
    @GetMapping("/{id}")
    public ParticipantResponse getById(@PathVariable Long id) {
        return participantService.getById(id);
    }
}
