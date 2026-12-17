
package ru.ithub.helpdesk.repository.file;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.ithub.helpdesk.config.JsonMapperFactory;
import ru.ithub.helpdesk.model.HistoryEntry;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileStoreTest {

    @TempDir
    Path tempDir;

    private JsonFileStore createStore(Path file) {
        return new JsonFileStore(file, JsonMapperFactory.create());
    }

    @Test
    void createsEmptyStoreWhenFileDoesNotExist() {
        Path file = tempDir.resolve("data.json");

        JsonFileStore store = createStore(file);

        assertNotNull(store);
        assertEquals(file, store.file());
        assertEquals(1, store.nextTicketId());
        assertEquals(1, store.nextCommentId());
        assertEquals(1, store.nextHistoryId());
        assertFalse(Files.exists(file));
    }

    @Test
    void savesDataToFile() throws Exception {
        Path file = tempDir.resolve("data.json");
        JsonFileStore store = createStore(file);

        HistoryEntry entry = new HistoryEntry(
                1,
                10,
                "status",
                null,
                "NEW",
                "Rostislav",
                Instant.parse("2026-12-17T10:00:00Z")
        );

        store.write(data -> {
            data.history.add(entry);
            return null;
        });

        assertTrue(Files.exists(file));
        assertTrue(Files.size(file) > 0);
    }

    @Test
    void loadsSavedDataAfterRestart() {
        Path file = tempDir.resolve("data.json");

        HistoryEntry entry = new HistoryEntry(
                5,
                10,
                "status",
                "NEW",
                "IN_PROGRESS",
                "Anna",
                Instant.parse("2026-12-17T10:00:00Z")
        );

        JsonFileStore firstStore = createStore(file);

        firstStore.write(data -> {
            data.history.add(entry);
            return null;
        });

        JsonFileStore secondStore = createStore(file);

        List<HistoryEntry> history =
                secondStore.read(data -> data.history);

        assertEquals(1, history.size());
        assertEquals(entry, history.get(0));
        assertEquals(6, secondStore.nextHistoryId());
    }

    @Test
    void handlesNullListsInJsonFile() throws Exception {
        Path file = tempDir.resolve("data.json");

        Files.writeString(file, """
                {
                  "tickets": null,
                  "comments": null,
                  "history": null
                }
                """);

        JsonFileStore store = createStore(file);

        assertNotNull(store.read(data -> data.tickets));
        assertNotNull(store.read(data -> data.comments));
        assertNotNull(store.read(data -> data.history));

        assertTrue(store.read(data -> data.tickets).isEmpty());
        assertTrue(store.read(data -> data.comments).isEmpty());
        assertTrue(store.read(data -> data.history).isEmpty());
    }

    @Test
    void throwsExceptionWhenJsonFileIsCorrupted() throws Exception {
        Path file = tempDir.resolve("data.json");

        Files.writeString(file, "{ invalid json");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> createStore(file)
        );

        assertTrue(exception.getMessage().contains("Не удалось прочитать файл данных"));
        assertEquals("{ invalid json", Files.readString(file));
    }
}
