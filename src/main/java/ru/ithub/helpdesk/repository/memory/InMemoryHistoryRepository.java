package ru.ithub.helpdesk.repository.memory;

import ru.ithub.helpdesk.model.HistoryEntry;
import ru.ithub.helpdesk.repository.HistoryRepository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryHistoryRepository implements HistoryRepository {
    private final List<HistoryEntry> storage = new CopyOnWriteArrayList<>();
    private final AtomicLong seq = new AtomicLong();

    @Override public long nextId() { return seq.incrementAndGet(); }

    @Override public HistoryEntry save(HistoryEntry entry) {
        storage.add(entry);
        return entry;
    }

    @Override public List<HistoryEntry> findByTicketId(long ticketId) {
        return storage.stream().filter(e -> e.getTicketId() == ticketId).toList();
    }
}
