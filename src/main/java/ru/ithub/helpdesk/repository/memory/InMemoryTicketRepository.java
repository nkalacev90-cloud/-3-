package ru.ithub.helpdesk.repository.memory;

import ru.ithub.helpdesk.model.Ticket;
import ru.ithub.helpdesk.repository.TicketRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTicketRepository implements TicketRepository {
    private final Map<Long, Ticket> storage = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong();

    @Override public long nextId() { return seq.incrementAndGet(); }

    @Override public Ticket save(Ticket ticket) {
        storage.put(ticket.getId(), ticket);
        return ticket;
    }

    @Override public Optional<Ticket> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override public List<Ticket> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparingLong(Ticket::getId))
                .toList();
    }
}
