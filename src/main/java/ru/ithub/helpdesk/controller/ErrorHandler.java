package ru.ithub.helpdesk.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import ru.ithub.helpdesk.dto.ErrorResponse;
import ru.ithub.helpdesk.exception.InvalidStatusTransitionException;
import ru.ithub.helpdesk.exception.NotFoundException;
import ru.ithub.helpdesk.exception.ValidationException;

public final class ErrorHandler {
    private ErrorHandler() {}

    public static void register(Javalin app) {
        app.exception(ValidationException.class, (e, ctx) ->
                ctx.status(HttpStatus.BAD_REQUEST).json(new ErrorResponse(e.getMessage())));

        app.exception(JsonProcessingException.class, (e, ctx) ->
                ctx.status(HttpStatus.BAD_REQUEST)
                   .json(new ErrorResponse("Некорректный JSON или недопустимое значение поля")));

        app.exception(NotFoundException.class, (e, ctx) ->
                ctx.status(HttpStatus.NOT_FOUND).json(new ErrorResponse(e.getMessage())));

        app.exception(InvalidStatusTransitionException.class, (e, ctx) ->
                ctx.status(HttpStatus.CONFLICT).json(new ErrorResponse(e.getMessage())));

        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR)
               .json(new ErrorResponse("Внутренняя ошибка сервера"));
        });
    }
}
