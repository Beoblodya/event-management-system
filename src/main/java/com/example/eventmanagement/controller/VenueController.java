
package com.example.eventmanagement.controller;

import com.example.eventmanagement.dto.request.CreateVenueRequest;
import com.example.eventmanagement.dto.response.VenueResponse;
import com.example.eventmanagement.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping
    public List<VenueResponse> findAll(
            @RequestParam(required = false) String name) {
        return venueService.findAll(name);
    }

    @GetMapping("/{id}")
    public VenueResponse getById(@PathVariable Long id) {
        return venueService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VenueResponse create(
            @Valid @RequestBody CreateVenueRequest request) {
        return venueService.create(request);
    }
}
