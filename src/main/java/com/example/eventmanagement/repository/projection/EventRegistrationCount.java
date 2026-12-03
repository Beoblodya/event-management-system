package com.example.eventmanagement.repository.projection;

/** Interface projection used for a database-side GROUP BY query. */
public interface EventRegistrationCount {

    Long getEventId();

    Long getTotal();
}
