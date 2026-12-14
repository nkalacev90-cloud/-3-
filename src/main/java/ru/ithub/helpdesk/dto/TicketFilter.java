package ru.ithub.helpdesk.dto;

import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Status;

public record TicketFilter(Status status, Category category, String assignee, String q) {}
