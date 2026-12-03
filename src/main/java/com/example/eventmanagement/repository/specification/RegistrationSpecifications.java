package com.example.eventmanagement.repository.specification;

import com.example.eventmanagement.entity.Registration;
import com.example.eventmanagement.enums.RegistrationStatus;
import org.springframework.data.jpa.domain.Specification;

public final class RegistrationSpecifications {

    private RegistrationSpecifications() {}

    public static Specification<Registration> withFilters(
        Long eventId, Long participantId, RegistrationStatus status
    ) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (eventId != null) {
                predicates.add(cb.equal(root.get("event").get("id"), eventId));
            }
            if (participantId != null) {
                predicates.add(cb.equal(root.get("participant").get("id"), participantId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
}
