package ru.ithub.helpdesk.service;

import ru.ithub.helpdesk.model.HistoryEntry;
import ru.ithub.helpdesk.repository.HistoryRepository;

import java.time.Instant;
import java.util.List;

public class HistoryService {
    private final HistoryRepository repo;

    public HistoryService(HistoryRepository repo) {
        this.repo = repo;
    }

    public void record(long ticketId, String field, String oldValue, String newValue, String changedBy) {
        repo.save(new HistoryEntry(repo.nextId(), ticketId, field,
                oldValue, newValue, changedBy, Instant.now()));
    }

    public List<HistoryEntry> list(long ticketId) {
        return repo.findByTicketId(ticketId);
    }
}
