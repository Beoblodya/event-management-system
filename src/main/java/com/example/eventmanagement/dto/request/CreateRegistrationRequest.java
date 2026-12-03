package com.example.eventmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateRegistrationRequest(
    @NotNull Long participantId,
    @NotNull Long ticketTypeId
) {}
