package ru.ithub.helpdesk.config;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.json.JavalinJackson;
import ru.ithub.helpdesk.controller.CommentController;
import ru.ithub.helpdesk.controller.ErrorHandler;
import ru.ithub.helpdesk.controller.TicketController;
import ru.ithub.helpdesk.repository.CommentRepository;
import ru.ithub.helpdesk.repository.HistoryRepository;
import ru.ithub.helpdesk.repository.TicketRepository;
import ru.ithub.helpdesk.repository.file.FileCommentRepository;
import ru.ithub.helpdesk.repository.file.FileHistoryRepository;
import ru.ithub.helpdesk.repository.file.FileTicketRepository;
import ru.ithub.helpdesk.repository.file.JsonFileStore;
import ru.ithub.helpdesk.repository.memory.InMemoryCommentRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryHistoryRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryTicketRepository;
import ru.ithub.helpdesk.service.CommentService;
import ru.ithub.helpdesk.service.HistoryService;
import ru.ithub.helpdesk.service.TicketService;

import java.nio.file.Path;
import java.util.Map;

public final class AppConfig {
    private AppConfig() {}

    /** Приложение с хранением в памяти. Каждый вызов даёт чистое хранилище (для тестов). */
    public static Javalin createApp() {
        return build(new InMemoryTicketRepository(),
                new InMemoryCommentRepository(),
                new InMemoryHistoryRepository());
    }

    /** Приложение с хранением в одном JSON-файле: при старте данные читаются из него. */
    public static Javalin createApp(Path dataFile) {
        JsonFileStore store = new JsonFileStore(dataFile, JsonMapperFactory.create());
        return build(new FileTicketRepository(store),
                new FileCommentRepository(store),
                new FileHistoryRepository(store));
    }

    private static Javalin build(TicketRepository ticketRepo,
                                 CommentRepository commentRepo,
                                 HistoryRepository historyRepo) {
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(JsonMapperFactory.create(), false));
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.anyHost()));
            // фронтенд лежит в src/main/resources/public и открывается на http://localhost:7070/
            config.staticFiles.add("/public", Location.CLASSPATH);
        });

        // зависимости передаём через конструкторы
        HistoryService historyService = new HistoryService(historyRepo);
        TicketService ticketService = new TicketService(ticketRepo, historyService);
        CommentService commentService = new CommentService(commentRepo, ticketService);

        ErrorHandler.register(app);
        app.get("/api/health", ctx -> ctx.json(Map.of("status", "ok")));
        new TicketController(ticketService, historyService).register(app);
        new CommentController(commentService).register(app);

        return app;
    }
}
