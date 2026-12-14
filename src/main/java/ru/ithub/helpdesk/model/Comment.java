package ru.ithub.helpdesk.model;

import java.time.Instant;

public record Comment(long id, long ticketId, String author, String text, Instant createdAt) {}
