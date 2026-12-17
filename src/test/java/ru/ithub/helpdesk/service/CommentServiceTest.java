

package ru.ithub.helpdesk.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.ithub.helpdesk.dto.CreateCommentRequest;
import ru.ithub.helpdesk.dto.CreateTicketRequest;
import ru.ithub.helpdesk.exception.NotFoundException;
import ru.ithub.helpdesk.exception.ValidationException;
import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Comment;
import ru.ithub.helpdesk.model.Priority;
import ru.ithub.helpdesk.repository.memory.InMemoryCommentRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryHistoryRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryTicketRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommentServiceTest {

    private CommentService commentService;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        var ticketRepository = new InMemoryTicketRepository();
        var historyRepository = new InMemoryHistoryRepository();
        var commentRepository = new InMemoryCommentRepository();

        var historyService = new HistoryService(historyRepository);

        ticketService = new TicketService(ticketRepository, historyService);
        commentService = new CommentService(commentRepository, ticketService);

        // Создаём заявку для тестирования комментариев
        ticketService.create(new CreateTicketRequest(
                "Проблема с компьютером",
                "Компьютер не включается",
                Category.TECHNICAL_PROBLEM,
                Priority.MEDIUM,
                "",
                "Rostislav"
        ));
    }

    @Test
    void addValidComment() {
        Comment comment = commentService.add(1,
                new CreateCommentRequest("Kolya", "Проблема решена"));

        assertNotNull(comment);
        assertEquals(1, comment.getId());
        assertEquals(1, comment.getTicketId());
        assertEquals("Kolya", comment.getAuthor());
        assertEquals("Проблема решена", comment.getText());
        assertNotNull(comment.getCreatedAt());
    }

    @Test
    void addCommentTrimsWhitespace() {
        Comment comment = commentService.add(1,
                new CreateCommentRequest("  Kolya  ", "  Всё работает  "));

        assertEquals("Kolya", comment.getAuthor());
        assertEquals("Всё работает", comment.getText());
    }

    @Test
    void addCommentWithNullRequestThrowsException() {
        assertThrows(ValidationException.class,
                () -> commentService.add(1, null));
    }

    @Test
    void addCommentWithEmptyAuthorThrowsException() {
        assertThrows(ValidationException.class,
                () -> commentService.add(1,
                        new CreateCommentRequest("", "Текст")));
    }

    @Test
    void addCommentWithEmptyTextThrowsException() {
        assertThrows(ValidationException.class,
                () -> commentService.add(1,
                        new CreateCommentRequest("Kolya", "")));
    }

    @Test
    void addCommentWithNullAuthorThrowsException() {
        assertThrows(ValidationException.class,
                () -> commentService.add(1,
                        new CreateCommentRequest(null, "Текст")));
    }

    @Test
    void addCommentWithNullTextThrowsException() {
        assertThrows(ValidationException.class,
                () -> commentService.add(1,
                        new CreateCommentRequest("Kolya", null)));
    }

    @Test
    void addCommentWithTooLongAuthorThrowsException() {
        String author = "A".repeat(101);

        assertThrows(ValidationException.class,
                () -> commentService.add(1,
                        new CreateCommentRequest(author, "Текст")));
    }

    @Test
    void addCommentWithTooLongTextThrowsException() {
        String text = "A".repeat(2001);

        assertThrows(ValidationException.class,
                () -> commentService.add(1,
                        new CreateCommentRequest("Kolya", text)));
    }

    @Test
    void addCommentToNonexistentTicketThrowsException() {
        assertThrows(NotFoundException.class,
                () -> commentService.add(999,
                        new CreateCommentRequest("Kolya", "Текст")));
    }

    @Test
    void listReturnsCommentsForTicket() {
        commentService.add(1,
                new CreateCommentRequest("Kolya", "Первый комментарий"));

        commentService.add(1,
                new CreateCommentRequest("Rostislav", "Второй комментарий"));

        List<Comment> comments = commentService.list(1);

        assertEquals(2, comments.size());
        assertEquals("Первый комментарий", comments.get(0).getText());
        assertEquals("Второй комментарий", comments.get(1).getText());
    }

    @Test
    void listWithoutCommentsReturnsEmptyList() {
        List<Comment> comments = commentService.list(1);

        assertNotNull(comments);
        assertTrue(comments.isEmpty());
    }

    @Test
    void listForNonexistentTicketThrowsException() {
        assertThrows(NotFoundException.class,
                () -> commentService.list(999));
    }
}
