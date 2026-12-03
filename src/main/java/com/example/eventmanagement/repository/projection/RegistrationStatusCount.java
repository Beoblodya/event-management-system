package com.example.eventmanagement.repository.projection;

import com.example.eventmanagement.enums.RegistrationStatus;

/** Interface projection used for a database-side GROUP BY query. */
public interface RegistrationStatusCount {

    RegistrationStatus getStatus();

    Long getTotal();
}
