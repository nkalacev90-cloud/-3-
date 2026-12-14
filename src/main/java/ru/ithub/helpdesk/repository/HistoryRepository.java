package ru.ithub.helpdesk.repository;

import ru.ithub.helpdesk.model.HistoryEntry;

import java.util.List;

public interface HistoryRepository {
    long nextId();
    HistoryEntry save(HistoryEntry entry);
    List<HistoryEntry> findByTicketId(long ticketId);
}
