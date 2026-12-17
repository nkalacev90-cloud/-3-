package ru.ithub.helpdesk.dto;

import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Priority;
import ru.ithub.helpdesk.model.Status;

/** Параметры поиска из строки запроса. Любое поле может быть null (фильтр не задан). */
public class TicketFilter {
    private final Status status;
    private final Category category;
    private final Priority priority;
    private final String audience;
    private final String assignee;
    private final String q;

    public TicketFilter(Status status, Category category, Priority priority,
                        String audience, String assignee, String q) {
        this.status = status;
        this.category = category;
        this.priority = priority;
        this.audience = audience;
        this.assignee = assignee;
        this.q = q;
    }

    public Status getStatus() { return status; }
    public Category getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public String getAudience() { return audience; }
    public String getAssignee() { return assignee; }
    public String getQ() { return q; }
}
