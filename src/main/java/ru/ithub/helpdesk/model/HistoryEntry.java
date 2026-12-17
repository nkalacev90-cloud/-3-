package ru.ithub.helpdesk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Objects;

/** Одна запись истории изменений заявки (что изменили, было, стало, кто и когда). Неизменяемая. */
public class HistoryEntry {
    private final long id;
    private final long ticketId;
    private final String field;
    private final String oldValue;
    private final String newValue;
    private final String changedBy;
    private final Instant changedAt;

    @JsonCreator
    public HistoryEntry(@JsonProperty("id") long id,
                        @JsonProperty("ticketId") long ticketId,
                        @JsonProperty("field") String field,
                        @JsonProperty("oldValue") String oldValue,
                        @JsonProperty("newValue") String newValue,
                        @JsonProperty("changedBy") String changedBy,
                        @JsonProperty("changedAt") Instant changedAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public long getId() { return id; }
    public long getTicketId() { return ticketId; }
    public String getField() { return field; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public String getChangedBy() { return changedBy; }
    public Instant getChangedAt() { return changedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HistoryEntry)) return false;
        HistoryEntry h = (HistoryEntry) o;
        return id == h.id && ticketId == h.ticketId && Objects.equals(field, h.field)
                && Objects.equals(oldValue, h.oldValue) && Objects.equals(newValue, h.newValue)
                && Objects.equals(changedBy, h.changedBy) && Objects.equals(changedAt, h.changedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, ticketId, field, oldValue, newValue, changedBy, changedAt);
    }

    @Override
    public String toString() {
        return "HistoryEntry{id=" + id + ", ticketId=" + ticketId + ", field='" + field + "', "
                + oldValue + " -> " + newValue + ", by='" + changedBy + "'}";
    }
}
