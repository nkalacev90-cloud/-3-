package ru.ithub.helpdesk.service;

import ru.ithub.helpdesk.dto.CreateCommentRequest;
import ru.ithub.helpdesk.exception.ValidationException;
import ru.ithub.helpdesk.model.Comment;
import ru.ithub.helpdesk.repository.CommentRepository;

import java.time.Instant;
import java.util.List;

public class CommentService {
    private final CommentRepository repo;
    private final TicketService ticketService;

    public CommentService(CommentRepository repo, TicketService ticketService) {
        this.repo = repo;
        this.ticketService = ticketService;
    }

    public Comment add(long ticketId, CreateCommentRequest req) {
        if (req == null) throw new ValidationException("Тело запроса пустое");
        ticketService.getById(ticketId);
        String author = Validators.requireText(req.getAuthor(), "author", 100);
        String text = Validators.requireText(req.getText(), "text", 2000);
        return repo.save(new Comment(repo.nextId(), ticketId, author, text, Instant.now()));
    }

    public List<Comment> list(long ticketId) {
        ticketService.getById(ticketId);
        return repo.findByTicketId(ticketId);
    }
}
