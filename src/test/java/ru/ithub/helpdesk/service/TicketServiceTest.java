
package ru.ithub.helpdesk.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.ithub.helpdesk.dto.AssignRequest;
import ru.ithub.helpdesk.dto.ChangeStatusRequest;
import ru.ithub.helpdesk.dto.CreateTicketRequest;
import ru.ithub.helpdesk.dto.TicketFilter;

import ru.ithub.helpdesk.exception.InvalidStatusTransitionException;
import ru.ithub.helpdesk.exception.NotFoundException;
import ru.ithub.helpdesk.exception.ValidationException;

import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Priority;
import ru.ithub.helpdesk.model.Status;
import ru.ithub.helpdesk.model.Ticket;

import ru.ithub.helpdesk.repository.memory.InMemoryHistoryRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryTicketRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicketServiceTest {

    private TicketService ticketService;
    private HistoryService historyService;

    @BeforeEach
    void setUp() {
        InMemoryTicketRepository ticketRepository =
                new InMemoryTicketRepository();

        InMemoryHistoryRepository historyRepository =
                new InMemoryHistoryRepository();

        historyService = new HistoryService(historyRepository);

        ticketService = new TicketService(
                ticketRepository,
                historyService
        );
    }

    private CreateTicketRequest createRequest(
            String title,
            String description,
            Category category,
            String author
    ) {
        return new CreateTicketRequest(
                title,
                description,
                category,
                Priority.MEDIUM,
                "",
                author
        );
    }

    private TicketFilter filter(
            Status status,
            Category category,
            String assignee,
            String query
    ) {
        return new TicketFilter(
                status,
                category,
                null,
                null,
                assignee,
                query
        );
    }

    @Test
    void create_validRequest_createsTicket() {
        Ticket ticket = ticketService.create(createRequest(
                "Не работает компьютер",
                "Компьютер не включается",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        assertNotNull(ticket);
        assertEquals("Не работает компьютер", ticket.getTitle());
        assertEquals(Status.NEW, ticket.getStatus());
        assertEquals(Category.EQUIPMENT, ticket.getCategory());
        assertEquals("Rostislav", ticket.getAuthor());
        assertNull(ticket.getAssignee());
        assertEquals(Priority.MEDIUM, ticket.getPriority());
    }

    @Test
    void create_validRequest_recordsHistory() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        var history = historyService.list(ticket.getId());

        assertEquals(1, history.size());
        assertEquals("status", history.get(0).getField());
        assertEquals("NEW", history.get(0).getNewValue());
        assertEquals("Rostislav", history.get(0).getChangedBy());
    }

    @Test
    void create_nullRequest_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> ticketService.create(null)
        );
    }

    @Test
    void create_nullCategory_throwsException() {
        CreateTicketRequest request = createRequest(
                "Проблема",
                "Описание",
                null,
                "Rostislav"
        );

        assertThrows(
                ValidationException.class,
                () -> ticketService.create(request)
        );
    }

    @Test
    void getById_existingTicket_returnsTicket() {
        Ticket created = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.TECHNICAL_PROBLEM,
                "Rostislav"
        ));

        Ticket found = ticketService.getById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals(created.getTitle(), found.getTitle());
    }

    @Test
    void getById_unknownId_throwsException() {
        assertThrows(
                NotFoundException.class,
                () -> ticketService.getById(999)
        );
    }

    @Test
    void search_byTitle_returnsMatchingTickets() {
        ticketService.create(createRequest(
                "Не работает компьютер",
                "Описание",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        ticketService.create(createRequest(
                "Проблема с доступом",
                "Описание",
                Category.ACCESS,
                "Kolya"
        ));

        List<Ticket> result = ticketService.search(
                filter(null, null, null, "компьютер")
        );

        assertEquals(1, result.size());
        assertTrue(result.get(0).getTitle().contains("компьютер"));
    }

    @Test
    void search_byStatusAndCategory_returnsMatchingTickets() {
        Ticket first = ticketService.create(createRequest(
                "Первая заявка",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.changeStatus(
                first.getId(),
                new ChangeStatusRequest(Status.IN_PROGRESS, "Admin")
        );

        ticketService.create(createRequest(
                "Вторая заявка",
                "Описание",
                Category.EQUIPMENT,
                "Kolya"
        ));

        List<Ticket> result = ticketService.search(
                filter(Status.IN_PROGRESS, Category.SOFTWARE, null, null)
        );

        assertEquals(1, result.size());
        assertEquals(first.getId(), result.get(0).getId());
    }

    @Test
    void changeStatus_validTransition_updatesStatus() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        Ticket updated = ticketService.changeStatus(
                ticket.getId(),
                new ChangeStatusRequest(Status.IN_PROGRESS, "Admin")
        );

        assertEquals(Status.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void changeStatus_validTransition_recordsHistory() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.changeStatus(
                ticket.getId(),
                new ChangeStatusRequest(Status.IN_PROGRESS, "Admin")
        );

        var history = historyService.list(ticket.getId());

        assertEquals(2, history.size());
        assertEquals("NEW", history.get(1).getOldValue());
        assertEquals("IN_PROGRESS", history.get(1).getNewValue());
    }

    @Test
    void changeStatus_invalidTransition_throwsException() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        assertThrows(
                InvalidStatusTransitionException.class,
                () -> ticketService.changeStatus(
                        ticket.getId(),
                        new ChangeStatusRequest(Status.RESOLVED, "Admin")
                )
        );
    }

    @Test
    void assign_validRequest_updatesAssignee() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        Ticket updated = ticketService.assign(
                ticket.getId(),
                new AssignRequest("Kolya", "Admin")
        );

        assertEquals("Kolya", updated.getAssignee());
    }

    @Test
    void assign_sameAssignee_doesNotAddHistory() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.assign(
                ticket.getId(),
                new AssignRequest("Kolya", "Admin")
        );

        ticketService.assign(
                ticket.getId(),
                new AssignRequest("Kolya", "Admin")
        );

        var history = historyService.list(ticket.getId());

        assertEquals(2, history.size());
    }

    @Test
    void assign_nullRequest_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> ticketService.assign(1, null)
        );
    }

    @Test
    void changeStatus_nullRequest_throwsException() {
        assertThrows(
                ValidationException.class,
                () -> ticketService.changeStatus(1, null)
        );
    }

    @Test
    void search_byTitleIgnoringCase_returnsMatchingTicket() {
        ticketService.create(createRequest(
                "Проблема с компьютером",
                "Описание",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        List<Ticket> result = ticketService.search(
                filter(null, null, null, "КОМПЬЮТЕРОМ")
        );

        assertEquals(1, result.size());
    }

    @Test
    void search_byDescription_returnsMatchingTicket() {
        ticketService.create(createRequest(
                "Проблема",
                "Не работает клавиатура",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        List<Ticket> result = ticketService.search(
                filter(null, null, null, "клавиатура")
        );

        assertEquals(1, result.size());
        assertEquals("Проблема", result.get(0).getTitle());
    }

    @Test
    void search_byAssignee_returnsMatchingTicket() {
        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.assign(
                ticket.getId(),
                new AssignRequest("Kolya", "Admin")
        );

        List<Ticket> result = ticketService.search(
                filter(null, null, "Kolya", null)
        );

        assertEquals(1, result.size());
        assertEquals("Kolya", result.get(0).getAssignee());
    }

    @Test
    void search_withoutMatches_returnsEmptyList() {
        ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        List<Ticket> result = ticketService.search(
                filter(null, null, null, "несуществующий запрос")
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void search_withEmptyQuery_returnsAllTickets() {
        ticketService.create(createRequest(
                "Первая заявка",
                "Описание 1",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.create(createRequest(
                "Вторая заявка",
                "Описание 2",
                Category.EQUIPMENT,
                "Kolya"
        ));

        List<Ticket> result = ticketService.search(
                filter(null, null, null, "")
        );

        assertEquals(2, result.size());
    }

    @Test
    void create_titleWithMaxLength_succeeds() {
        String title = "A".repeat(200);

        Ticket ticket = ticketService.create(createRequest(
                title,
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        assertEquals(200, ticket.getTitle().length());
    }

    @Test
    void create_titleTooLong_throwsValidationException() {
        String title = "A".repeat(201);

        assertThrows(ValidationException.class, () ->
                ticketService.create(createRequest(
                        title,
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                ))
        );
    }

    @Test
    void create_authorWithMaxLength_succeeds() {
        String author = "A".repeat(100);

        Ticket ticket = ticketService.create(createRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                author
        ));

        assertEquals(100, ticket.getAuthor().length());
    }

    @Test
    void create_authorTooLong_throwsValidationException() {
        String author = "A".repeat(101);

        assertThrows(ValidationException.class, () ->
                ticketService.create(createRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        author
                ))
        );
    }
}
