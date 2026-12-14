package ru.ithub.helpdesk.model;

public enum Status {
    NEW, IN_PROGRESS, RESOLVED, CLOSED;

    /** Допустимые переходы: CLOSED конечный, из него выхода нет. */
    public boolean canTransitionTo(Status target) {
        return switch (this) {
            case NEW -> target == IN_PROGRESS || target == CLOSED;
            case IN_PROGRESS -> target == RESOLVED || target == NEW;
            case RESOLVED -> target == CLOSED || target == IN_PROGRESS;
            case CLOSED -> false;
        };
    }
}
