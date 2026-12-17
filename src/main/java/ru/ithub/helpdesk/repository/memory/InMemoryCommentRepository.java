package ru.ithub.helpdesk.repository.memory;

import ru.ithub.helpdesk.model.Comment;
import ru.ithub.helpdesk.repository.CommentRepository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryCommentRepository implements CommentRepository {
    private final List<Comment> storage = new CopyOnWriteArrayList<>();
    private final AtomicLong seq = new AtomicLong();

    @Override public long nextId() { return seq.incrementAndGet(); }

    @Override public Comment save(Comment comment) {
        storage.add(comment);
        return comment;
    }

    @Override public List<Comment> findByTicketId(long ticketId) {
        return storage.stream().filter(c -> c.getTicketId() == ticketId).toList();
    }
}
