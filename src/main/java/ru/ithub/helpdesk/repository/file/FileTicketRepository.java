package ru.ithub.helpdesk.repository.file;

import ru.ithub.helpdesk.model.Ticket;
import ru.ithub.helpdesk.repository.TicketRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class FileTicketRepository implements TicketRepository {
    private final JsonFileStore store;

    public FileTicketRepository(JsonFileStore store) {
        this.store = store;
    }

    @Override
    public long nextId() {
        return store.nextTicketId();
    }

    @Override
    public Ticket save(Ticket ticket) {
        return store.write(data -> {
            for (int i = 0; i < data.tickets.size(); i++) {
                if (data.tickets.get(i).getId() == ticket.getId()) {
                    data.tickets.set(i, ticket);
                    return ticket;
                }
            }
            data.tickets.add(ticket);
            return ticket;
        });
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return store.read(data -> data.tickets.stream().filter(t -> t.getId() == id).findFirst());
    }

    @Override
    public List<Ticket> findAll() {
        return store.read(data -> data.tickets.stream()
                .sorted(Comparator.comparingLong(Ticket::getId))
                .toList());
    }
}
