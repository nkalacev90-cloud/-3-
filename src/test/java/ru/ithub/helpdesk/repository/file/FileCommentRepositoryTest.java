package ru.ithub.helpdesk.repository.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.ithub.helpdesk.config.JsonMapperFactory;
import ru.ithub.helpdesk.model.Comment;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileCommentRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonFileStore store;
    private FileCommentRepository repository;

    @BeforeEach
    void setUp() {
        store = new JsonFileStore(
                tempDir.resolve("comments.json"),
                JsonMapperFactory.create()
        );

        repository = new FileCommentRepository(store);
    }

    @Test
    void nextIdReturnsIncreasingValues() {
        long first = repository.nextId();
        long second = repository.nextId();

        assertTrue(second > first);
    }

    @Test
    void saveAddsComment() {
        Comment comment = createComment(1, 10, "Anna", "Помогите с доступом");

        repository.save(comment);

        List<Comment> comments = repository.findByTicketId(10);

        assertEquals(1, comments.size());
        assertEquals("Anna", comments.get(0).getAuthor());
        assertEquals("Помогите с доступом", comments.get(0).getText());
    }

    @Test
    void findByTicketIdReturnsOnlyMatchingComments() {
        repository.save(createComment(1, 10, "Anna", "Первый комментарий"));
        repository.save(createComment(2, 20, "Rostislav", "Второй комментарий"));
        repository.save(createComment(3, 10, "Kolya", "Третий комментарий"));

        List<Comment> comments = repository.findByTicketId(10);

        assertEquals(2, comments.size());
        assertTrue(comments.stream().allMatch(c -> c.getTicketId() == 10));
    }

    @Test
    void findByTicketIdReturnsEmptyListWhenNoCommentsExist() {
        List<Comment> comments = repository.findByTicketId(999);

        assertNotNull(comments);
        assertTrue(comments.isEmpty());
    }

    @Test
    void savedCommentCanBeLoadedAfterRestart() {
        repository.save(createComment(1, 10, "Anna", "Проверка сохранения"));

        JsonFileStore restartedStore = new JsonFileStore(
                tempDir.resolve("comments.json"),
                JsonMapperFactory.create()
        );

        FileCommentRepository restartedRepository =
                new FileCommentRepository(restartedStore);

        List<Comment> comments = restartedRepository.findByTicketId(10);

        assertEquals(1, comments.size());
        assertEquals("Проверка сохранения", comments.get(0).getText());
    }

    private Comment createComment(long id, long ticketId, String author, String text) {
        return new Comment(
                id,
                ticketId,
                author,
                text,
                Instant.parse("2026-12-17T10:00:00Z")
        );
    }
}