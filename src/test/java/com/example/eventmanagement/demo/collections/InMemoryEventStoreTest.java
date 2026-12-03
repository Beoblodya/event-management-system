package com.example.eventmanagement.demo.collections;

import com.example.eventmanagement.entity.Participant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryEventStoreTest {

    @Test
    void shouldStoreParticipantAndRejectDuplicateEmailIgnoringCase() {
        InMemoryEventStore store = new InMemoryEventStore();

        assertTrue(store.saveParticipant(new Participant("Ada Lovelace", "ADA@example.com")));
        assertFalse(store.saveParticipant(new Participant("Ada L.", "ada@example.com")));
        assertEquals("Ada Lovelace", store.findParticipantByEmail("ada@EXAMPLE.com")
            .orElseThrow().getName());
    }
}
