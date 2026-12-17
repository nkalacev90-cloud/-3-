package ru.ithub.helpdesk.dto;

/** Тело запроса POST /api/tickets/{id}/comments. */
public class CreateCommentRequest {
    private String author;
    private String text;

    public CreateCommentRequest() {}

    public CreateCommentRequest(String author, String text) {
        this.author = author;
        this.text = text;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
