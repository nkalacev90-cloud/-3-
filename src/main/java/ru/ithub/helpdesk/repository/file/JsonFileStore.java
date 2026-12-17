package ru.ithub.helpdesk.repository.file;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.ithub.helpdesk.model.Comment;
import ru.ithub.helpdesk.model.HistoryEntry;
import ru.ithub.helpdesk.model.Ticket;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/**
 * Единое хранилище в одном JSON-файле: заявки, комментарии и история.
 * При создании читает файл (если он есть), при каждом изменении перезаписывает его целиком.
 * Все три файловых репозитория работают с одним экземпляром этого класса.
 */
public class JsonFileStore {

    /** Содержимое файла. */
    public static class Data {
        public List<Ticket> tickets = new ArrayList<>();
        public List<Comment> comments = new ArrayList<>();
        public List<HistoryEntry> history = new ArrayList<>();
    }

    /** allowedStatuses вычисляется из статуса, в файл его писать не нужно. */
    @JsonIgnoreProperties("allowedStatuses")
    private abstract static class TicketMixin {}

    private final Path file;
    private final ObjectMapper mapper;
    private final Data data;
    private final AtomicLong ticketSeq;
    private final AtomicLong commentSeq;
    private final AtomicLong historySeq;

    public JsonFileStore(Path file, ObjectMapper baseMapper) {
        this.file = file;
        this.mapper = baseMapper.copy().addMixIn(Ticket.class, TicketMixin.class);
        this.data = load();
        // номера продолжаются с максимального из файла
        this.ticketSeq = new AtomicLong(data.tickets.stream().mapToLong(Ticket::getId).max().orElse(0));
        this.commentSeq = new AtomicLong(data.comments.stream().mapToLong(Comment::getId).max().orElse(0));
        this.historySeq = new AtomicLong(data.history.stream().mapToLong(HistoryEntry::getId).max().orElse(0));
    }

    public Path file() {
        return file;
    }

    public long nextTicketId() { return ticketSeq.incrementAndGet(); }
    public long nextCommentId() { return commentSeq.incrementAndGet(); }
    public long nextHistoryId() { return historySeq.incrementAndGet(); }

    /** Чтение данных. Внутри action нельзя отдавать наружу изменяемые внутренние списки. */
    public synchronized <T> T read(Function<Data, T> action) {
        return action.apply(data);
    }

    /** Изменение данных: после action файл сразу перезаписывается. */
    public synchronized <T> T write(Function<Data, T> action) {
        T result = action.apply(data);
        persist();
        return result;
    }

    private Data load() {
        try {
            if (!Files.exists(file) || Files.size(file) == 0) {
                return new Data();
            }
            Data loaded = mapper.readValue(file.toFile(), Data.class);
            if (loaded.tickets == null) loaded.tickets = new ArrayList<>();
            if (loaded.comments == null) loaded.comments = new ArrayList<>();
            if (loaded.history == null) loaded.history = new ArrayList<>();
            return loaded;
        } catch (IOException e) {
            // Не затираем файл молча: иначе при следующем сохранении все заявки потеряются
            throw new IllegalStateException("Не удалось прочитать файл данных " + file.toAbsolutePath()
                    + " (" + e.getMessage() + "). Файл не изменён: исправьте его или удалите,"
                    + " чтобы начать с пустого хранилища.", e);
        }
    }

    /** Пишем во временный файл и подменяем основной, чтобы сбой не оставил наполовину записанный файл. */
    private void persist() {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), data);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить данные в файл " + file.toAbsolutePath(), e);
        }
    }
}
