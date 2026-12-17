package ru.ithub.helpdesk.repository;

import ru.ithub.helpdesk.model.Comment;

import java.util.List;

public interface CommentRepository {
    long nextId();
    Comment save(Comment comment);
    List<Comment> findByTicketId(long ticketId);
}
