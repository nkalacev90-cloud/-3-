package ru.ithub.helpdesk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Objects;

/** Комментарий к заявке. Неизменяемый. */
public class Comment {
    private final long id;
    private final long ticketId;
    private final String author;
    private final String text;
    private final Instant createdAt;

    @JsonCreator
    public Comment(@JsonProperty("id") long id,
                   @JsonProperty("ticketId") long ticketId,
                   @JsonProperty("author") String author,
                   @JsonProperty("text") String text,
                   @JsonProperty("createdAt") Instant createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public long getTicketId() { return ticketId; }
    public String getAuthor() { return author; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Comment)) return false;
        Comment c = (Comment) o;
        return id == c.id && ticketId == c.ticketId && Objects.equals(author, c.author)
                && Objects.equals(text, c.text) && Objects.equals(createdAt, c.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, ticketId, author, text, createdAt);
    }

    @Override
    public String toString() {
        return "Comment{id=" + id + ", ticketId=" + ticketId + ", author='" + author + "', text='" + text + "'}";
    }
}
