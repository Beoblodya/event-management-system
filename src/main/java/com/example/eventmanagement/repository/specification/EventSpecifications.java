package com.example.eventmanagement.repository.specification;

import com.example.eventmanagement.entity.Event;
import com.example.eventmanagement.enums.EventStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Reusable, composable JPA predicates for the event search endpoint. */
public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<Event> withFilters(
        String name,
        LocalDateTime dateFrom,
        LocalDateTime dateTo,
        EventStatus status,
        Long venueId
    ) {
        return (root, query, criteriaBuilder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                String pattern = "%" + name.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.<String>get("name")), pattern
                ));
            }

            if (dateFrom != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                    root.get("startDate"), dateFrom
                ));
            }

            if (dateTo != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                    root.get("startDate"), dateTo
                ));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (venueId != null) {
                predicates.add(criteriaBuilder.equal(root.get("venue").get("id"), venueId));
            }

            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
}
