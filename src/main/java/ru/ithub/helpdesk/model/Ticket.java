package ru.ithub.helpdesk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Заявка. Объект неизменяемый: для изменений есть withStatus и withAssignee, они возвращают копию. */
@JsonIgnoreProperties(value = "allowedStatuses", allowGetters = true)
public class Ticket {
    private final long id;
    private final String title;
    private final String description;
    private final Category category;
    private final Priority priority;
    private final String audience;
    private final Status status;
    private final String author;
    private final String assignee;
    private final Instant createdAt;
    private final Instant updatedAt;

    // @JsonCreator нужен, чтобы Jackson мог собрать заявку из JSON (при чтении файла с данными)
    @JsonCreator
    public Ticket(@JsonProperty("id") long id,
                  @JsonProperty("title") String title,
                  @JsonProperty("description") String description,
                  @JsonProperty("category") Category category,
                  @JsonProperty("priority") Priority priority,
                  @JsonProperty("audience") String audience,
                  @JsonProperty("status") Status status,
                  @JsonProperty("author") String author,
                  @JsonProperty("assignee") String assignee,
                  @JsonProperty("createdAt") Instant createdAt,
                  @JsonProperty("updatedAt") Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.audience = audience;
        this.status = status;
        this.author = author;
        this.assignee = assignee;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public String getAudience() { return audience; }
    public Status getStatus() { return status; }
    public String getAuthor() { return author; }
    public String getAssignee() { return assignee; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public Ticket withStatus(Status newStatus) {
        return new Ticket(id, title, description, category, priority, audience, newStatus,
                author, assignee, createdAt, Instant.now());
    }

    public Ticket withAssignee(String newAssignee) {
        return new Ticket(id, title, description, category, priority, audience, status,
                author, newAssignee, createdAt, Instant.now());
    }

    /** Статусы, в которые можно перевести заявку сейчас. Попадает в JSON как allowedStatuses, фронтенд берёт их отсюда. */
    public List<Status> getAllowedStatuses() {
        return Arrays.stream(Status.values()).filter(status::canTransitionTo).toList();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ticket)) return false;
        Ticket t = (Ticket) o;
        return id == t.id && Objects.equals(title, t.title) && Objects.equals(description, t.description)
                && category == t.category && priority == t.priority && Objects.equals(audience, t.audience)
                && status == t.status && Objects.equals(author, t.author) && Objects.equals(assignee, t.assignee)
                && Objects.equals(createdAt, t.createdAt) && Objects.equals(updatedAt, t.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, category, priority, audience, status,
                author, assignee, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return "Ticket{id=" + id + ", title='" + title + "', category=" + category + ", priority=" + priority
                + ", status=" + status + ", author='" + author + "', assignee='" + assignee + "'}";
    }
}
