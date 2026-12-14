package ru.ithub.helpdesk.model;

import java.time.Instant;

public record HistoryEntry(
        long id,
        long ticketId,
        String field,
        String oldValue,
        String newValue,
        String changedBy,
        Instant changedAt
) {}
