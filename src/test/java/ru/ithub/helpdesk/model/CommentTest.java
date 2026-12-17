
package ru.ithub.helpdesk.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CommentTest {

    private final Instant createdAt =
            Instant.parse("2026-12-17T10:00:00Z");

    private Comment createComment() {
        return new Comment(
                1,
                10,
                "Anna",
                "Помогите с доступом",
                createdAt
        );
    }

    @Test
    void equalsReturnsTrueForSameObject() {
        Comment comment = createComment();

        assertEquals(comment, comment);
    }

    @Test
    void equalsReturnsFalseForNull() {
        Comment comment = createComment();

        assertNotEquals(null, comment);
    }

    @Test
    void equalsReturnsFalseForDifferentClass() {
        Comment comment = createComment();

        assertNotEquals(comment, "Comment");
    }

    @Test
    void equalsReturnsTrueForEqualObjects() {
        Comment first = createComment();
        Comment second = createComment();

        assertEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenIdIsDifferent() {
        Comment first = createComment();

        Comment second = new Comment(
                2, 10, "Anna", "Помогите с доступом", createdAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenTicketIdIsDifferent() {
        Comment first = createComment();

        Comment second = new Comment(
                1, 20, "Anna", "Помогите с доступом", createdAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenAuthorIsDifferent() {
        Comment first = createComment();

        Comment second = new Comment(
                1, 10, "Rostislav", "Помогите с доступом", createdAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenTextIsDifferent() {
        Comment first = createComment();

        Comment second = new Comment(
                1, 10, "Anna", "Другой текст", createdAt
        );

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseWhenCreatedAtIsDifferent() {
        Comment first = createComment();

        Comment second = new Comment(
                1,
                10,
                "Anna",
                "Помогите с доступом",
                Instant.parse("2026-12-18T10:00:00Z")
        );

        assertNotEquals(first, second);
    }

    @Test
    void hashCodeReturnsSameValueForEqualObjects() {
        Comment first = createComment();
        Comment second = createComment();

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void toStringReturnsExpectedRepresentation() {
        Comment comment = createComment();

        assertEquals(
                "Comment{id=1, ticketId=10, author='Anna', text='Помогите с доступом'}",
                comment.toString()
        );
    }

    @Test
    void equalsAndHashCodeSupportNullFields() {
        Comment first = new Comment(1, 10, null, null, null);
        Comment second = new Comment(1, 10, null, null, null);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
