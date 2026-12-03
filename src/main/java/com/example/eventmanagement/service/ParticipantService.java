package com.example.eventmanagement.service;

import com.example.eventmanagement.dto.request.CreateParticipantRequest;
import com.example.eventmanagement.dto.response.ParticipantResponse;
import com.example.eventmanagement.entity.Participant;
import com.example.eventmanagement.exceptions.ParticipantEmailAlreadyExistsException;
import com.example.eventmanagement.exceptions.ParticipantNotFoundException;
import com.example.eventmanagement.repository.ParticipantRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParticipantService {

    private final ParticipantRepository participantRepository;

    public ParticipantService(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    @Transactional
    public ParticipantResponse create(CreateParticipantRequest request) {
        if (participantRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ParticipantEmailAlreadyExistsException(request.email());
        }
        try {
            Participant participant = participantRepository.saveAndFlush(
                new Participant(request.name(), request.email())
            );
            return toResponse(participant);
        } catch (DataIntegrityViolationException ex) {
            throw new ParticipantEmailAlreadyExistsException(request.email());
        }
    }

    @Transactional(readOnly = true)
    public ParticipantResponse getById(Long id) {
        return participantRepository.findById(id).map(ParticipantService::toResponse)
            .orElseThrow(() -> new ParticipantNotFoundException(id));
    }

    private static ParticipantResponse toResponse(Participant participant) {
        return new ParticipantResponse(participant.getId(), participant.getName(), participant.getEmail());
    }
}
