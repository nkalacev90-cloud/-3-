package ru.ithub.helpdesk.dto;

import ru.ithub.helpdesk.model.Status;

public record ChangeStatusRequest(Status status, String changedBy) {}
