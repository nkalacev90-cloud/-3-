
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

    @Test
    void create_validRequest_createsTicket() {
        CreateTicketRequest request = new CreateTicketRequest(
                "Не работает компьютер",
                "Компьютер не включается",
                Category.EQUIPMENT,
                "Rostislav"
        );

        Ticket ticket = ticketService.create(request);

        assertNotNull(ticket);
        assertEquals("Не работает компьютер", ticket.title());
        assertEquals(Status.NEW, ticket.status());
        assertEquals(Category.EQUIPMENT, ticket.category());
        assertEquals("Rostislav", ticket.author());
        assertNull(ticket.assignee());
    }

    @Test
    void create_validRequest_recordsHistory() {
        Ticket ticket = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                )
        );

        var history = historyService.list(ticket.id());

        assertEquals(1, history.size());
        assertEquals("status", history.get(0).field());
        assertEquals("NEW", history.get(0).newValue());
        assertEquals("Rostislav", history.get(0).changedBy());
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
        CreateTicketRequest request = new CreateTicketRequest(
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
        Ticket created = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.TECHNICAL_PROBLEM,
                        "Rostislav"
                )
        );

        Ticket found = ticketService.getById(created.id());

        assertEquals(created.id(), found.id());
        assertEquals(created.title(), found.title());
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
        ticketService.create(new CreateTicketRequest(
                "Не работает компьютер",
                "Описание",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        ticketService.create(new CreateTicketRequest(
                "Проблема с доступом",
                "Описание",
                Category.ACCESS,
                "Kolya"
        ));

        List<Ticket> result = ticketService.search(
                new TicketFilter(null, null, null, "компьютер")
        );

        assertEquals(1, result.size());
        assertTrue(result.get(0).title().contains("компьютер"));
    }

    @Test
    void search_byStatusAndCategory_returnsMatchingTickets() {
        Ticket first = ticketService.create(new CreateTicketRequest(
                "Первая заявка",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.changeStatus(
                first.id(),
                new ChangeStatusRequest(Status.IN_PROGRESS, "Admin")
        );

        ticketService.create(new CreateTicketRequest(
                "Вторая заявка",
                "Описание",
                Category.EQUIPMENT,
                "Kolya"
        ));

        List<Ticket> result = ticketService.search(
                new TicketFilter(
                        Status.IN_PROGRESS,
                        Category.SOFTWARE,
                        null,
                        null
                )
        );

        assertEquals(1, result.size());
        assertEquals(first.id(), result.get(0).id());
    }

    @Test
    void changeStatus_validTransition_updatesStatus() {
        Ticket ticket = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                )
        );

        Ticket updated = ticketService.changeStatus(
                ticket.id(),
                new ChangeStatusRequest(Status.IN_PROGRESS, "Admin")
        );

        assertEquals(Status.IN_PROGRESS, updated.status());
    }

    @Test
    void changeStatus_validTransition_recordsHistory() {
        Ticket ticket = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                )
        );

        ticketService.changeStatus(
                ticket.id(),
                new ChangeStatusRequest(Status.IN_PROGRESS, "Admin")
        );

        var history = historyService.list(ticket.id());

        assertEquals(2, history.size());
        assertEquals("NEW", history.get(1).oldValue());
        assertEquals("IN_PROGRESS", history.get(1).newValue());
    }

    @Test
    void changeStatus_invalidTransition_throwsException() {
        Ticket ticket = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                )
        );

        assertThrows(
                InvalidStatusTransitionException.class,
                () -> ticketService.changeStatus(
                        ticket.id(),
                        new ChangeStatusRequest(Status.RESOLVED, "Admin")
                )
        );
    }

    @Test
    void assign_validRequest_updatesAssignee() {
        Ticket ticket = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                )
        );

        Ticket updated = ticketService.assign(
                ticket.id(),
                new AssignRequest("Kolya", "Admin")
        );

        assertEquals("Kolya", updated.assignee());
    }

    @Test
    void assign_sameAssignee_doesNotAddHistory() {
        Ticket ticket = ticketService.create(
                new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        "Rostislav"
                )
        );

        ticketService.assign(
                ticket.id(),
                new AssignRequest("Kolya", "Admin")
        );

        ticketService.assign(
                ticket.id(),
                new AssignRequest("Kolya", "Admin")
        );

        var history = historyService.list(ticket.id());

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
        ticketService.create(new CreateTicketRequest(
                "Проблема с компьютером",
                "Описание",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        List<Ticket> result = ticketService.search(
                new TicketFilter(null, null, null, "КОМПЬЮТЕРОМ")
        );

        assertEquals(1, result.size());
    }

    @Test
    void search_byDescription_returnsMatchingTicket() {
        ticketService.create(new CreateTicketRequest(
                "Проблема",
                "Не работает клавиатура",
                Category.EQUIPMENT,
                "Rostislav"
        ));

        List<Ticket> result = ticketService.search(
                new TicketFilter(null, null, null, "клавиатура")
        );

        assertEquals(1, result.size());
        assertEquals("Проблема", result.get(0).title());
    }

    @Test
    void search_byAssignee_returnsMatchingTicket() {
        Ticket ticket = ticketService.create(new CreateTicketRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.assign(
                ticket.id(),
                new AssignRequest("Kolya", "Admin")
        );

        List<Ticket> result = ticketService.search(
                new TicketFilter(null, null, "Kolya", null)
        );

        assertEquals(1, result.size());
        assertEquals("Kolya", result.get(0).assignee());
    }

    @Test
    void search_withoutMatches_returnsEmptyList() {
        ticketService.create(new CreateTicketRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        List<Ticket> result = ticketService.search(
                new TicketFilter(null, null, null, "несуществующий запрос")
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void search_withEmptyQuery_returnsAllTickets() {
        ticketService.create(new CreateTicketRequest(
                "Первая заявка",
                "Описание 1",
                Category.SOFTWARE,
                "Rostislav"
        ));

        ticketService.create(new CreateTicketRequest(
                "Вторая заявка",
                "Описание 2",
                Category.EQUIPMENT,
                "Kolya"
        ));

        List<Ticket> result = ticketService.search(
                new TicketFilter(null, null, null, "")
        );

        assertEquals(2, result.size());
    }

    @Test
    void create_titleWithMaxLength_succeeds() {
        String title = "A".repeat(200);

        Ticket ticket = ticketService.create(new CreateTicketRequest(
                title,
                "Описание",
                Category.SOFTWARE,
                "Rostislav"
        ));

        assertEquals(200, ticket.title().length());
    }

    @Test
    void create_titleTooLong_throwsValidationException() {
        String title = "A".repeat(201);

        assertThrows(ValidationException.class, () ->
                ticketService.create(new CreateTicketRequest(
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

        Ticket ticket = ticketService.create(new CreateTicketRequest(
                "Проблема",
                "Описание",
                Category.SOFTWARE,
                author
        ));

        assertEquals(100, ticket.author().length());
    }

    @Test
    void create_authorTooLong_throwsValidationException() {
        String author = "A".repeat(101);

        assertThrows(ValidationException.class, () ->
                ticketService.create(new CreateTicketRequest(
                        "Проблема",
                        "Описание",
                        Category.SOFTWARE,
                        author
                ))
        );
    }

}
