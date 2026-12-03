package com.example.eventmanagement.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketCodeGeneratorTest {

    private final TicketCodeGenerator generator = new TicketCodeGenerator();

    @Test
    void generatesCodeInRequiredFormat() {
        assertEquals("EVT-12-00091", generator.generate(12L, 91L));
    }

    @Test
    void rejectsMissingIdentifiers() {
        assertThrows(IllegalArgumentException.class, () -> generator.generate(null, 91L));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(12L, null));
    }
}
