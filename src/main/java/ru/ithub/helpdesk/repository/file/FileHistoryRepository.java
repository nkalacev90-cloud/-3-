package ru.ithub.helpdesk.repository.file;

import ru.ithub.helpdesk.model.HistoryEntry;
import ru.ithub.helpdesk.repository.HistoryRepository;

import java.util.List;

public class FileHistoryRepository implements HistoryRepository {
    private final JsonFileStore store;

    public FileHistoryRepository(JsonFileStore store) {
        this.store = store;
    }

    @Override
    public long nextId() {
        return store.nextHistoryId();
    }

    @Override
    public HistoryEntry save(HistoryEntry entry) {
        return store.write(data -> {
            data.history.add(entry);
            return entry;
        });
    }

    @Override
    public List<HistoryEntry> findByTicketId(long ticketId) {
        return store.read(data -> data.history.stream()
                .filter(e -> e.getTicketId() == ticketId)
                .toList());
    }
}
