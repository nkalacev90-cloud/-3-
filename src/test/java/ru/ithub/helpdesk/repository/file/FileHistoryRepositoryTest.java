package ru.ithub.helpdesk.repository.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.ithub.helpdesk.config.JsonMapperFactory;
import ru.ithub.helpdesk.model.HistoryEntry;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileHistoryRepositoryTest {

    @TempDir
    Path tempDir;

    private FileHistoryRepository repository;

    @BeforeEach
    void setUp() {
        JsonFileStore store = new JsonFileStore(
                tempDir.resolve("history.json"),
                JsonMapperFactory.create()
        );

        repository = new FileHistoryRepository(store);
    }

    @Test
    void nextIdReturnsIncreasingValues() {
        long first = repository.nextId();
        long second = repository.nextId();

        assertTrue(second > first);
    }

    @Test
    void saveAddsHistoryEntry() {
        HistoryEntry entry = createEntry(1, 10, "status", null, "NEW");

        repository.save(entry);

        List<HistoryEntry> entries = repository.findByTicketId(10);

        assertEquals(1, entries.size());
        assertEquals("status", entries.get(0).getField());
        assertEquals("NEW", entries.get(0).getNewValue());
    }

    @Test
    void findByTicketIdReturnsOnlyMatchingEntries() {
        repository.save(createEntry(1, 10, "status", null, "NEW"));
        repository.save(createEntry(2, 20, "assignee", null, "Anna"));
        repository.save(createEntry(3, 10, "status", "NEW", "IN_PROGRESS"));

        List<HistoryEntry> entries = repository.findByTicketId(10);

        assertEquals(2, entries.size());
        assertTrue(entries.stream().allMatch(e -> e.getTicketId() == 10));
    }

    @Test
    void findByTicketIdReturnsEmptyListWhenNoEntriesExist() {
        List<HistoryEntry> entries = repository.findByTicketId(999);

        assertNotNull(entries);
        assertTrue(entries.isEmpty());
    }

    @Test
    void savedEntryCanBeLoadedAfterRestart() {
        HistoryEntry entry = createEntry(
                1, 10, "status", null, "NEW"
        );

        repository.save(entry);

        JsonFileStore restartedStore = new JsonFileStore(
                tempDir.resolve("history.json"),
                JsonMapperFactory.create()
        );

        FileHistoryRepository restartedRepository =
                new FileHistoryRepository(restartedStore);

        List<HistoryEntry> entries =
                restartedRepository.findByTicketId(10);

        assertEquals(1, entries.size());
        assertEquals(entry, entries.get(0));
    }

    private HistoryEntry createEntry(
            long id,
            long ticketId,
            String field,
            String oldValue,
            String newValue
    ) {
        return new HistoryEntry(
                id,
                ticketId,
                field,
                oldValue,
                newValue,
                "Rostislav",
                Instant.parse("2026-12-17T10:00:00Z")
        );
    }
}