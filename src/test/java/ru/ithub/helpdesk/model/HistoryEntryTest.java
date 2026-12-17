
package ru.ithub.helpdesk.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class HistoryEntryTest {

    private final Instant changedAt =
            Instant.parse("2026-12-17T10:00:00Z");

    private HistoryEntry createEntry() {
        return new HistoryEntry(
                1,
                10,
                "status",
                "NEW",
                "IN_PROGRESS",
                "Rostislav",
                changedAt
        );
    }

    @Test
    void equalsReturnsTrueForSameObject() {
        HistoryEntry entry = createEntry();

        assertEquals(entry, entry);
    }

    @Test
    void equalsReturnsFalseForNull() {
        assertNotEquals(null, createEntry());
    }

    @Test
    void equalsReturnsFalseForDifferentClass() {
        assertNotEquals(createEntry(), "HistoryEntry");
    }

    @Test
    void equalsReturnsTrueForEqualObjects() {
        assertEquals(createEntry(), createEntry());
    }

    @Test
    void equalsReturnsFalseWhenIdIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                2, 10, "status", "NEW", "IN_PROGRESS",
                "Rostislav", changedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenTicketIdIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                1, 20, "status", "NEW", "IN_PROGRESS",
                "Rostislav", changedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenFieldIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                1, 10, "assignee", "NEW", "IN_PROGRESS",
                "Rostislav", changedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenOldValueIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                1, 10, "status", "IN_PROGRESS", "IN_PROGRESS",
                "Rostislav", changedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenNewValueIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                1, 10, "status", "NEW", "CLOSED",
                "Rostislav", changedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenChangedByIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                1, 10, "status", "NEW", "IN_PROGRESS",
                "Anna", changedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenChangedAtIsDifferent() {
        HistoryEntry first = createEntry();

        HistoryEntry second = new HistoryEntry(
                1, 10, "status", "NEW", "IN_PROGRESS",
                "Rostislav",
                Instant.parse("2026-12-18T10:00:00Z")
        );

        assertNotEquals(first, second);
    }

    @Test
    void hashCodeReturnsSameValueForEqualObjects() {
        HistoryEntry first = createEntry();
        HistoryEntry second = createEntry();

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void toStringReturnsExpectedRepresentation() {
        HistoryEntry entry = createEntry();

        assertEquals(
                "HistoryEntry{id=1, ticketId=10, field='status', NEW -> IN_PROGRESS, by='Rostislav'}",
                entry.toString()
        );
    }

    @Test
    void equalsAndHashCodeSupportNullFields() {
        HistoryEntry first = new HistoryEntry(
                1, 10, null, null, null, null, null
        );

        HistoryEntry second = new HistoryEntry(
                1, 10, null, null, null, null, null
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
