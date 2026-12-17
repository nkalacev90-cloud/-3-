
package ru.ithub.helpdesk.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TicketTest {

    private final Instant createdAt =
            Instant.parse("2026-12-17T10:00:00Z");

    private final Instant updatedAt =
            Instant.parse("2026-12-17T11:00:00Z");

    private Ticket createTicket() {
        return new Ticket(
                1,
                "Не работает доступ",
                "Не могу войти в систему",
                Category.ACCESS,
                Priority.MEDIUM,
                "Students",
                Status.NEW,
                "Rostislav",
                "Anna",
                createdAt,
                updatedAt
        );
    }

    @Test
    void equalsReturnsTrueForSameObject() {
        Ticket ticket = createTicket();

        assertEquals(ticket, ticket);
    }

    @Test
    void equalsReturnsFalseForNull() {
        assertNotEquals(null, createTicket());
    }

    @Test
    void equalsReturnsFalseForDifferentClass() {
        assertNotEquals(createTicket(), "Ticket");
    }

    @Test
    void equalsReturnsTrueForEqualObjects() {
        assertEquals(createTicket(), createTicket());
    }

    @Test
    void equalsReturnsFalseWhenIdIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                2, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenTitleIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Другая заявка", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenDescriptionIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Другое описание",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenCategoryIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                null, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenPriorityIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, null, "Students",
                Status.NEW, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenAudienceIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Teachers",
                Status.NEW, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenStatusIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                null, "Rostislav", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenAuthorIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Kolya", "Anna", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenAssigneeIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Kolya", createdAt, updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenCreatedAtIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Anna",
                Instant.parse("2026-12-18T10:00:00Z"), updatedAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenUpdatedAtIsDifferent() {
        Ticket first = createTicket();

        Ticket second = new Ticket(
                1, "Не работает доступ", "Не могу войти в систему",
                Category.ACCESS, Priority.MEDIUM, "Students",
                Status.NEW, "Rostislav", "Anna",
                createdAt, Instant.parse("2026-12-18T11:00:00Z")
        );

        assertNotEquals(first, second);
    }

    @Test
    void hashCodeReturnsSameValueForEqualObjects() {
        Ticket first = createTicket();
        Ticket second = createTicket();

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void toStringReturnsExpectedRepresentation() {
        Ticket ticket = createTicket();

        assertEquals(
                "Ticket{id=1, title='Не работает доступ', category=ACCESS, priority=MEDIUM, status=NEW, author='Rostislav', assignee='Anna'}",
                ticket.toString()
        );
    }

    @Test
    void equalsAndHashCodeSupportNullFields() {
        Ticket first = new Ticket(
                1, null, null, null, null, null,
                null, null, null, null, null
        );

        Ticket second = new Ticket(
                1, null, null, null, null, null,
                null, null, null, null, null
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
