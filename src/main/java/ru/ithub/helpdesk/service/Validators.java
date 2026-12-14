package ru.ithub.helpdesk.service;

import ru.ithub.helpdesk.exception.ValidationException;

final class Validators {
    private Validators() {}

    static String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Поле " + field + " обязательно");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException("Поле " + field + " длиннее " + maxLength + " символов");
        }
        return trimmed;
    }
}
