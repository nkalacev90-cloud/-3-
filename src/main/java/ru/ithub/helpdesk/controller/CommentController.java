package ru.ithub.helpdesk.controller;

import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import ru.ithub.helpdesk.dto.CreateCommentRequest;
import ru.ithub.helpdesk.service.CommentService;

public class CommentController {
    private final CommentService comments;

    public CommentController(CommentService comments) {
        this.comments = comments;
    }

    public void register(Javalin app) {
        app.post("/api/tickets/{id}/comments", ctx ->
                ctx.status(HttpStatus.CREATED)
                   .json(comments.add(Params.id(ctx), ctx.bodyAsClass(CreateCommentRequest.class))));

        app.get("/api/tickets/{id}/comments", ctx ->
                ctx.json(comments.list(Params.id(ctx))));
    }
}
