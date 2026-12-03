package com.example.eventmanagement.service;

import com.example.eventmanagement.dto.response.EventStatisticsResponse;
import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.enums.RegistrationStatus;
import com.example.eventmanagement.exceptions.EventNotFoundException;
import com.example.eventmanagement.repository.EventRepository;
import com.example.eventmanagement.repository.RegistrationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EventStatisticsService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final String currency;

    public EventStatisticsService(EventRepository eventRepository,
                                  RegistrationRepository registrationRepository,
                                  @Value("${app.currency:EUR}") String currency) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.currency = currency;
    }

    @Transactional(readOnly = true)
    public EventStatisticsResponse getStatistics(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException(eventId));
        List<Registration> registrations = registrationRepository
            .findAllByEvent_IdOrderByCreatedAtDesc(eventId);

        long confirmed = registrations.stream()
            .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED).count();
        long attended = registrations.stream()
            .filter(r -> r.getStatus() == RegistrationStatus.ATTENDED).count();
        long cancelled = registrations.stream()
            .filter(r -> r.getStatus() == RegistrationStatus.CANCELLED).count();
        long active = registrations.size() - cancelled;
        BigDecimal revenue = registrations.stream()
            .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED
                || r.getStatus() == RegistrationStatus.ATTENDED)
            .map(Registration::getPriceAtRegistration)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new EventStatisticsResponse(eventId, event.getName(), event.getCapacity(),
            registrations.size(), confirmed, attended, cancelled,
            Math.max(0L, event.getCapacity() - active), revenue, currency);
    }
}
