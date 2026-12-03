package com.example.eventmanagement.service;

import com.example.eventmanagement.dto.request.CreateVenueRequest;
import com.example.eventmanagement.dto.response.VenueResponse;
import com.example.eventmanagement.entity.Venue;
import com.example.eventmanagement.exceptions.VenueNotFoundException;
import com.example.eventmanagement.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    @Transactional
    public VenueResponse create(CreateVenueRequest request) {
        Venue venue = venueRepository.save(new Venue(
            request.name(), request.address(), request.capacity()
        ));
        return toResponse(venue);
    }

    @Transactional(readOnly = true)
    public VenueResponse getById(Long id) {
        return venueRepository.findById(id).map(VenueService::toResponse)
            .orElseThrow(() -> new VenueNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<VenueResponse> findAll(String name) {
        List<Venue> venues = name == null || name.isBlank()
            ? venueRepository.findAll()
            : venueRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name);
        return venues.stream().map(VenueService::toResponse).toList();
    }

    private static VenueResponse toResponse(Venue venue) {
        return new VenueResponse(venue.getId(), venue.getName(), venue.getAddress(), venue.getCapacity());
    }
}
