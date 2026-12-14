package ru.ithub.helpdesk.model;

import java.time.Instant;

public record Ticket(
        long id,
        String title,
        String description,
        Category category,
        Status status,
        String author,
        String assignee,
        Instant createdAt,
        Instant updatedAt
) {
    public Ticket withStatus(Status newStatus) {
        return new Ticket(id, title, description, category, newStatus,
                author, assignee, createdAt, Instant.now());
    }

    public Ticket withAssignee(String newAssignee) {
        return new Ticket(id, title, description, category, status,
                author, newAssignee, createdAt, Instant.now());
    }
}
