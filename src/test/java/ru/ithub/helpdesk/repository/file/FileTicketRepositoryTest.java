
package ru.ithub.helpdesk.repository.file;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.ithub.helpdesk.config.JsonMapperFactory;
import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Priority;
import ru.ithub.helpdesk.model.Status;
import ru.ithub.helpdesk.model.Ticket;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileTicketRepositoryTest {

    @TempDir
    Path tempDir;

    private FileTicketRepository createRepository() {
        JsonFileStore store = new JsonFileStore(
                tempDir.resolve("tickets.json"),
                JsonMapperFactory.create()
        );
        return new FileTicketRepository(store);
    }

    private Ticket createTicket(long id, String title) {
        Instant now = Instant.parse("2026-12-17T10:00:00Z");

        return new Ticket(
                id,
                title,
                "Описание заявки",
                Category.ACCESS,
                Priority.MEDIUM,
                "",
                Status.NEW,
                "Rostislav",
                null,
                now,
                now
        );
    }

    @Test
    void nextIdReturnsIncreasingValues() {
        FileTicketRepository repository = createRepository();

        assertEquals(1, repository.nextId());
        assertEquals(2, repository.nextId());
        assertEquals(3, repository.nextId());
    }

    @Test
    void saveAddsNewTicket() {
        FileTicketRepository repository = createRepository();
        Ticket ticket = createTicket(1, "Новая заявка");

        Ticket saved = repository.save(ticket);

        assertEquals(ticket, saved);
        assertEquals(Optional.of(ticket), repository.findById(1));
    }

    @Test
    void saveUpdatesExistingTicket() {
        FileTicketRepository repository = createRepository();

        Ticket original = createTicket(1, "Старая заявка");
        Ticket updated = createTicket(1, "Обновленная заявка");

        repository.save(original);
        repository.save(updated);

        assertEquals(Optional.of(updated), repository.findById(1));
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findByIdReturnsEmptyWhenTicketDoesNotExist() {
        FileTicketRepository repository = createRepository();

        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void findAllReturnsTicketsSortedById() {
        FileTicketRepository repository = createRepository();

        Ticket third = createTicket(3, "Третья");
        Ticket first = createTicket(1, "Первая");
        Ticket second = createTicket(2, "Вторая");

        repository.save(third);
        repository.save(first);
        repository.save(second);

        List<Ticket> tickets = repository.findAll();

        assertEquals(3, tickets.size());
        assertEquals(1, tickets.get(0).getId());
        assertEquals(2, tickets.get(1).getId());
        assertEquals(3, tickets.get(2).getId());
    }

    @Test
    void savedTicketCanBeLoadedAfterRestart() {
        Path file = tempDir.resolve("tickets.json");

        JsonFileStore firstStore = new JsonFileStore(
                file, JsonMapperFactory.create()
        );

        FileTicketRepository firstRepository =
                new FileTicketRepository(firstStore);

        Ticket ticket = createTicket(5, "Заявка после перезапуска");
        firstRepository.save(ticket);

        JsonFileStore secondStore = new JsonFileStore(
                file, JsonMapperFactory.create()
        );

        FileTicketRepository secondRepository =
                new FileTicketRepository(secondStore);

        assertEquals(Optional.of(ticket), secondRepository.findById(5));
        assertEquals(6, secondRepository.nextId());
    }
}
