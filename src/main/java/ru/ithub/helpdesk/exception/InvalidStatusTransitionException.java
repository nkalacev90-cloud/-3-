package ru.ithub.helpdesk.exception;

import ru.ithub.helpdesk.model.Status;

public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(Status from, Status to) {
        super("Переход статуса " + from + " -> " + to + " недопустим");
    }
}
