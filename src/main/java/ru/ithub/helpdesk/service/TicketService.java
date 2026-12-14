package ru.ithub.helpdesk.service;

import ru.ithub.helpdesk.dto.AssignRequest;
import ru.ithub.helpdesk.dto.ChangeStatusRequest;
import ru.ithub.helpdesk.dto.CreateTicketRequest;
import ru.ithub.helpdesk.dto.TicketFilter;
import ru.ithub.helpdesk.exception.InvalidStatusTransitionException;
import ru.ithub.helpdesk.exception.NotFoundException;
import ru.ithub.helpdesk.exception.ValidationException;
import ru.ithub.helpdesk.model.Status;
import ru.ithub.helpdesk.model.Ticket;
import ru.ithub.helpdesk.repository.TicketRepository;

import java.time.Instant;
import java.util.List;

public class TicketService {
    private final TicketRepository repo;
    private final HistoryService history;

    public TicketService(TicketRepository repo, HistoryService history) {
        this.repo = repo;
        this.history = history;
    }

    public synchronized Ticket create(CreateTicketRequest req) {
        if (req == null) throw new ValidationException("Тело запроса пустое");
        String title = Validators.requireText(req.title(), "title", 200);
        String author = Validators.requireText(req.author(), "author", 100);
        if (req.category() == null) throw new ValidationException("Поле category обязательно");
        String description = req.description() == null ? "" : req.description().trim();

        Instant now = Instant.now();
        Ticket ticket = new Ticket(repo.nextId(), title, description, req.category(),
                Status.NEW, author, null, now, now);
        repo.save(ticket);
        history.record(ticket.id(), "status", null, Status.NEW.name(), author);
        return ticket;
    }

    public Ticket getById(long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Заявка с id=" + id + " не найдена"));
    }

    public List<Ticket> search(TicketFilter f) {
        String q = f.q() == null ? "" : f.q().trim().toLowerCase();
        return repo.findAll().stream()
                .filter(t -> f.status() == null || t.status() == f.status())
                .filter(t -> f.category() == null || t.category() == f.category())
                .filter(t -> f.assignee() == null || f.assignee().equalsIgnoreCase(t.assignee()))
                .filter(t -> q.isEmpty()
                        || t.title().toLowerCase().contains(q)
                        || t.description().toLowerCase().contains(q))
                .toList();
    }

    public synchronized Ticket changeStatus(long id, ChangeStatusRequest req) {
        if (req == null || req.status() == null) throw new ValidationException("Поле status обязательно");
        String by = Validators.requireText(req.changedBy(), "changedBy", 100);

        Ticket ticket = getById(id);
        if (!ticket.status().canTransitionTo(req.status())) {
            throw new InvalidStatusTransitionException(ticket.status(), req.status());
        }
        Ticket updated = repo.save(ticket.withStatus(req.status()));
        history.record(id, "status", ticket.status().name(), req.status().name(), by);
        return updated;
    }

    public synchronized Ticket assign(long id, AssignRequest req) {
        if (req == null) throw new ValidationException("Тело запроса пустое");
        String assignee = Validators.requireText(req.assignee(), "assignee", 100);
        String by = Validators.requireText(req.changedBy(), "changedBy", 100);

        Ticket ticket = getById(id);
        if (assignee.equals(ticket.assignee())) {
            return ticket;
        }
        Ticket updated = repo.save(ticket.withAssignee(assignee));
        history.record(id, "assignee", ticket.assignee(), assignee, by);
        return updated;
    }
}
