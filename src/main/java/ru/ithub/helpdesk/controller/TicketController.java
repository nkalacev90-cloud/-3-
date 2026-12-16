package ru.ithub.helpdesk.controller;

import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import ru.ithub.helpdesk.dto.AssignRequest;
import ru.ithub.helpdesk.dto.ChangeStatusRequest;
import ru.ithub.helpdesk.dto.CreateTicketRequest;
import ru.ithub.helpdesk.dto.TicketFilter;
import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Priority;
import ru.ithub.helpdesk.model.Status;
import ru.ithub.helpdesk.service.HistoryService;
import ru.ithub.helpdesk.service.TicketService;

public class TicketController {
    private final TicketService tickets;
    private final HistoryService history;

    public TicketController(TicketService tickets, HistoryService history) {
        this.tickets = tickets;
        this.history = history;
    }

    public void register(Javalin app) {
        app.post("/api/tickets", ctx ->
                ctx.status(HttpStatus.CREATED)
                   .json(tickets.create(ctx.bodyAsClass(CreateTicketRequest.class))));

        app.get("/api/tickets", ctx -> {
            TicketFilter filter = new TicketFilter(
                    Params.optionalEnum(Status.class, ctx.queryParam("status"), "status"),
                    Params.optionalEnum(Category.class, ctx.queryParam("category"), "category"),
                    Params.optionalEnum(Priority.class, ctx.queryParam("priority"), "priority"),
                    ctx.queryParam("audience"),
                    ctx.queryParam("assignee"),
                    ctx.queryParam("q"));
            ctx.json(tickets.search(filter));
        });

        app.get("/api/tickets/{id}", ctx ->
                ctx.json(tickets.getById(Params.id(ctx))));

        app.patch("/api/tickets/{id}/status", ctx ->
                ctx.json(tickets.changeStatus(Params.id(ctx), ctx.bodyAsClass(ChangeStatusRequest.class))));

        app.patch("/api/tickets/{id}/assignee", ctx ->
                ctx.json(tickets.assign(Params.id(ctx), ctx.bodyAsClass(AssignRequest.class))));

        app.get("/api/tickets/{id}/history", ctx -> {
            long id = Params.id(ctx);
            tickets.getById(id);
            ctx.json(history.list(id));
        });
    }
}
