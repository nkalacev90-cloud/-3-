package ru.ithub.helpdesk.repository.file;

import ru.ithub.helpdesk.model.Comment;
import ru.ithub.helpdesk.repository.CommentRepository;

import java.util.List;

public class FileCommentRepository implements CommentRepository {
    private final JsonFileStore store;

    public FileCommentRepository(JsonFileStore store) {
        this.store = store;
    }

    @Override
    public long nextId() {
        return store.nextCommentId();
    }

    @Override
    public Comment save(Comment comment) {
        return store.write(data -> {
            data.comments.add(comment);
            return comment;
        });
    }

    @Override
    public List<Comment> findByTicketId(long ticketId) {
        return store.read(data -> data.comments.stream()
                .filter(c -> c.getTicketId() == ticketId)
                .toList());
    }
}
