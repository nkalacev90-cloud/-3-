package ru.ithub.helpdesk.dto;

import ru.ithub.helpdesk.model.Category;
import ru.ithub.helpdesk.model.Priority;

/** Тело запроса POST /api/tickets. Jackson создаёт пустой объект и заполняет его через сеттеры. */
public class CreateTicketRequest {
    private String title;
    private String description;
    private Category category;
    private Priority priority;
    private String audience;
    private String author;

    public CreateTicketRequest() {}

    public CreateTicketRequest(String title, String description, Category category,
                               Priority priority, String audience, String author) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.audience = audience;
        this.author = author;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public String getAudience() { return audience; }
    public void setAudience(String audience) { this.audience = audience; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
