package com.anaskhaloul.nexusdesk.api;

import com.anaskhaloul.nexusdesk.domain.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

public final class ApiModels {
    private ApiModels() { }
    public static class CreateTicketRequest {
        @NotBlank @Size(max = 140) public String title;
        @NotBlank @Size(max = 2400) public String description;
        @NotNull public TicketCategory category;
        @NotNull public TicketPriority priority;
        @NotBlank @Size(max = 90) public String requester;
        @NotBlank @Email @Size(max = 180) public String requesterEmail;
    }
    public static class UpdateStatusRequest { @NotNull public TicketStatus status; @NotBlank @Size(max = 90) public String actor; }
    public static class AssignRequest { @Size(max = 90) public String assignee; @NotBlank @Size(max = 90) public String actor; }
    public static class CommentRequest { @NotBlank @Size(max = 90) public String actor; @NotBlank @Size(max = 500) public String message; }
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TicketView {
        public Long id; public String ticketKey; public String title; public String description;
        public TicketCategory category; public TicketPriority priority; public TicketStatus status;
        public String requester; public String requesterEmail; public String assignee;
        public LocalDateTime createdAt; public LocalDateTime updatedAt; public LocalDateTime dueAt;
        public List<ActivityView> activities;
    }
    public static class ActivityView { public Long id; public ActivityType type; public String actor; public String message; public LocalDateTime createdAt; }
    public static class DashboardView {
        public long open; public long unassigned; public long urgent; public long overdue; public long createdToday;
        public List<TicketView> recent;
    }
}
