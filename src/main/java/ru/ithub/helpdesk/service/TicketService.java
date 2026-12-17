package ru.ithub.helpdesk.service;

import ru.ithub.helpdesk.dto.AssignRequest;
import ru.ithub.helpdesk.dto.ChangeStatusRequest;
import ru.ithub.helpdesk.dto.CreateTicketRequest;
import ru.ithub.helpdesk.dto.TicketFilter;
import ru.ithub.helpdesk.exception.InvalidStatusTransitionException;
import ru.ithub.helpdesk.exception.NotFoundException;
import ru.ithub.helpdesk.exception.ValidationException;
import ru.ithub.helpdesk.model.Priority;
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
        String title = Validators.requireText(req.getTitle(), "title", 200);
        String author = Validators.requireText(req.getAuthor(), "author", 100);
        if (req.getCategory() == null) throw new ValidationException("Поле category обязательно");
        String description = req.getDescription() == null ? "" : req.getDescription().trim();
        Priority priority = req.getPriority() == null ? Priority.MEDIUM : req.getPriority();
        String audience = req.getAudience() == null ? "" : req.getAudience().trim();
        if (audience.length() > 50) throw new ValidationException("Поле audience длиннее 50 символов");

        Instant now = Instant.now();
        Ticket ticket = new Ticket(repo.nextId(), title, description, req.getCategory(),
                priority, audience, Status.NEW, author, null, now, now);
        repo.save(ticket);
        history.record(ticket.getId(), "status", null, Status.NEW.name(), author);
        return ticket;
    }

    public Ticket getById(long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Заявка с id=" + id + " не найдена"));
    }

    public List<Ticket> search(TicketFilter f) {
        String q = f.getQ() == null ? "" : f.getQ().trim().toLowerCase();
        return repo.findAll().stream()
                .filter(t -> f.getStatus() == null || t.getStatus() == f.getStatus())
                .filter(t -> f.getCategory() == null || t.getCategory() == f.getCategory())
                .filter(t -> f.getPriority() == null || t.getPriority() == f.getPriority())
                .filter(t -> f.getAudience() == null || f.getAudience().isBlank() || f.getAudience().trim().equals(t.getAudience()))
                .filter(t -> f.getAssignee() == null || f.getAssignee().equalsIgnoreCase(t.getAssignee()))
                .filter(t -> q.isEmpty()
                        || t.getTitle().toLowerCase().contains(q)
                        || t.getDescription().toLowerCase().contains(q))
                .toList();
    }

    public synchronized Ticket changeStatus(long id, ChangeStatusRequest req) {
        if (req == null || req.getStatus() == null) throw new ValidationException("Поле status обязательно");
        String by = Validators.requireText(req.getChangedBy(), "changedBy", 100);

        Ticket ticket = getById(id);
        if (!ticket.getStatus().canTransitionTo(req.getStatus())) {
            throw new InvalidStatusTransitionException(ticket.getStatus(), req.getStatus());
        }
        Ticket updated = repo.save(ticket.withStatus(req.getStatus()));
        history.record(id, "status", ticket.getStatus().name(), req.getStatus().name(), by);
        return updated;
    }

    public synchronized Ticket assign(long id, AssignRequest req) {
        if (req == null) throw new ValidationException("Тело запроса пустое");
        String assignee = Validators.requireText(req.getAssignee(), "assignee", 100);
        String by = Validators.requireText(req.getChangedBy(), "changedBy", 100);

        Ticket ticket = getById(id);
        if (assignee.equals(ticket.getAssignee())) {
            return ticket;
        }
        Ticket updated = repo.save(ticket.withAssignee(assignee));
        history.record(id, "assignee", ticket.getAssignee(), assignee, by);
        return updated;
    }
}
