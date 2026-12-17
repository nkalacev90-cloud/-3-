package ru.ithub.helpdesk.dto;

import ru.ithub.helpdesk.model.Status;

/** Тело запроса PATCH /api/tickets/{id}/status. */
public class ChangeStatusRequest {
    private Status status;
    private String changedBy;

    public ChangeStatusRequest() {}

    public ChangeStatusRequest(Status status, String changedBy) {
        this.status = status;
        this.changedBy = changedBy;
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
}
