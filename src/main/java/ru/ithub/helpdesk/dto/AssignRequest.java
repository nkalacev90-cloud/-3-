package ru.ithub.helpdesk.dto;

/** Тело запроса PATCH /api/tickets/{id}/assignee. */
public class AssignRequest {
    private String assignee;
    private String changedBy;

    public AssignRequest() {}

    public AssignRequest(String assignee, String changedBy) {
        this.assignee = assignee;
        this.changedBy = changedBy;
    }

    public String getAssignee() { return assignee; }
    public void setAssignee(String assignee) { this.assignee = assignee; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
}
