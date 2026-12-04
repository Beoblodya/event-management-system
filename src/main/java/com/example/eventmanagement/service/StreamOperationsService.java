package com.example.eventmanagement.service;

import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.entity.Ticket;
import com.example.eventmanagement.enums.EventStatus;
import com.example.eventmanagement.enums.RegistrationStatus;
import com.example.eventmanagement.repository.EventRepository;
import com.example.eventmanagement.repository.RegistrationRepository;
import com.example.eventmanagement.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@Transactional(readOnly = true)
public class StreamOperationsService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final TicketRepository ticketRepository;

    public StreamOperationsService(
            EventRepository eventRepository,
            RegistrationRepository registrationRepository,
            TicketRepository ticketRepository
    ) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.ticketRepository = ticketRepository;
    }

    /**
     * Stream API: получает опубликованные мероприятия, которые ещё не начались,
     * фильтрует их и сортирует по дате начала. toList() — терминальная операция.
     */
    public List<Event> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();
        // stream() создаёт поток; filter() — промежуточная операция, оставляющая только нужные элементы.
        return eventRepository.findAll().stream()
                .filter(event -> event.getStatus() == EventStatus.PUBLISHED)
                .filter(event -> event.getStartDate().isAfter(now))
                // sorted() сортирует поток; toList() завершает обработку и собирает результат в List.
                .sorted(Comparator.comparing(Event::getStartDate))
                .toList();
    }

    /** Stream API: применяет необязательные фильтры по датам и площадке, затем сортирует результат. */
    public List<Event> filterEvents(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            Long venueId
    ) {
        // Каждый filter() — промежуточная операция: null означает, что соответствующий фильтр не задан.
        return eventRepository.findAll().stream()
                .filter(event -> dateFrom == null || !event.getStartDate().isBefore(dateFrom))
                .filter(event -> dateTo == null || !event.getStartDate().isAfter(dateTo))
                .filter(event -> venueId == null || event.getVenue().getId().equals(venueId))
                .sorted(Comparator.comparing(Event::getStartDate))
                .toList();
    }

    /** Optional: отсутствие не возвращает null. */
    public Optional<Ticket> findTicket(String code) {
        return ticketRepository.findByCode(code);
    }

    /** groupingBy() группирует регистрации по статусу, counting() считает элементы в каждой группе. */
    public Map<RegistrationStatus, Long> groupRegistrationsByStatus() {
        return registrationRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Registration::getStatus,
                        Collectors.counting()
                ));
    }

    /** groupingBy() группирует регистрации по ID мероприятия, counting() считает регистрации в группе. */
    public Map<Long, Long> groupRegistrationsByEvent() {
        return registrationRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        registration -> registration.getEvent().getId(),
                        Collectors.counting()
                ));
    }

    /** map() извлекает ID участников, distinct() убирает повторы, count() возвращает число уникальных ID. */
    public long countUniqueParticipants(Long eventId) {
        // map() преобразует Registration в ID участника; distinct() и count() дают число уникальных участников.
        return registrationRepository.findAllByEvent_IdOrderByCreatedAtDesc(eventId).stream()
                .map(registration -> registration.getParticipant().getId())
                .distinct()
                .count();
    }

    /** filter() оставляет оплачиваемые статусы, map() извлекает цену, reduce() суммирует цены. */
    public BigDecimal calculateRevenue(Long eventId) {
        // reduce() — терминальная операция: складывает BigDecimal, начиная с BigDecimal.ZERO.
        return registrationRepository.findAllByEvent_IdOrderByCreatedAtDesc(eventId).stream()
                .filter(registration -> registration.getStatus() == RegistrationStatus.CONFIRMED
                        || registration.getStatus() == RegistrationStatus.ATTENDED)
                .map(Registration::getPriceAtRegistration)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
