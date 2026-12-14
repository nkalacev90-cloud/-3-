package ru.ithub.helpdesk.dto;

import ru.ithub.helpdesk.model.Category;

public record CreateTicketRequest(String title, String description, Category category, String author) {}
