package com.example.eventmanagement.repository;

import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.enums.RegistrationStatus;
import com.example.eventmanagement.repository.projection.EventRegistrationCount;
import com.example.eventmanagement.repository.projection.RegistrationStatusCount;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long>, JpaSpecificationExecutor<Registration> {

    boolean existsByEvent_IdAndParticipant_Id(Long eventId, Long participantId);

    Optional<Registration> findByEvent_IdAndParticipant_Id(Long eventId, Long participantId);

    long countByEvent_IdAndStatusNot(Long eventId, RegistrationStatus excludedStatus);

    long countByTicketType_IdAndStatusNot(Long ticketTypeId, RegistrationStatus excludedStatus);

    @EntityGraph(attributePaths = {"event", "participant", "ticketType", "ticket"})
    Optional<Registration> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"event", "participant", "ticketType", "ticket"})
    List<Registration> findAllByEvent_IdOrderByCreatedAtDesc(Long eventId);

    @Query("""
        select r.status as status, count(r) as total
        from Registration r
        where r.event.id = :eventId
        group by r.status
        order by r.status
        """)
    List<RegistrationStatusCount> countGroupedByStatus(@Param("eventId") Long eventId);

    @Query("""
        select r.event.id as eventId, count(r) as total
        from Registration r
        group by r.event.id
        order by r.event.id
        """)
    List<EventRegistrationCount> countGroupedByEvent();
}
