package ru.ithub.helpdesk.controller;

import io.javalin.http.Context;
import ru.ithub.helpdesk.exception.ValidationException;

final class Params {
    private Params() {}

    static long id(Context ctx) {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new ValidationException("id должен быть числом");
        }
    }

    /** Пустое значение означает "фильтр не задан". */
    static <E extends Enum<E>> E optionalEnum(Class<E> type, String raw, String name) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Enum.valueOf(type, raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Недопустимое значение " + name + ": " + raw);
        }
    }
}
