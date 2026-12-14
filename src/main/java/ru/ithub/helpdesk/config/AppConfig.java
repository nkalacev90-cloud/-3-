package ru.ithub.helpdesk.config;

import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import ru.ithub.helpdesk.controller.CommentController;
import ru.ithub.helpdesk.controller.ErrorHandler;
import ru.ithub.helpdesk.controller.TicketController;
import ru.ithub.helpdesk.repository.CommentRepository;
import ru.ithub.helpdesk.repository.HistoryRepository;
import ru.ithub.helpdesk.repository.TicketRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryCommentRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryHistoryRepository;
import ru.ithub.helpdesk.repository.memory.InMemoryTicketRepository;
import ru.ithub.helpdesk.service.CommentService;
import ru.ithub.helpdesk.service.HistoryService;
import ru.ithub.helpdesk.service.TicketService;

import java.util.Map;

public final class AppConfig {
    private AppConfig() {}

    public static Javalin createApp() {
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(JsonMapperFactory.create(), false));
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.anyHost()));
        });

        TicketRepository ticketRepo = new InMemoryTicketRepository();
        CommentRepository commentRepo = new InMemoryCommentRepository();
        HistoryRepository historyRepo = new InMemoryHistoryRepository();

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
