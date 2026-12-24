package com.anaskhaloul.nexusdesk.domain;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets", indexes = {
        @Index(name = "idx_ticket_status_priority", columnList = "status,priority"),
        @Index(name = "idx_ticket_created", columnList = "created_at")
})
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "ticket_key", nullable = false, unique = true, length = 24)
    private String ticketKey;
    @Column(nullable = false, length = 140)
    private String title;
    @Column(nullable = false, length = 2400)
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private TicketCategory category;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private TicketPriority priority;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private TicketStatus status;
    @Column(nullable = false, length = 90)
    private String requester;
    @Column(name = "requester_email", nullable = false, length = 180)
    private String requesterEmail;
    @Column(name = "demo_sample", nullable = false)
    private boolean demoSample;
    @Column(length = 90)
    private String assignee;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    @Version
    private Long version;

    protected Ticket() { }

    public Ticket(String ticketKey, String title, String description, TicketCategory category,
                  TicketPriority priority, String requester, String requesterEmail,
                  String assignee, LocalDateTime createdAt, boolean demoSample) {
        this.ticketKey = ticketKey;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.requester = requester;
        this.requesterEmail = requesterEmail;
        this.demoSample = demoSample;
        this.assignee = assignee;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.dueAt = createdAt.plusHours(priority.getSlaHours());
        this.status = assignee == null ? TicketStatus.NEW : TicketStatus.ASSIGNED;
    }

    public void assign(String assignee) {
        this.assignee = assignee;
        if (assignee != null && status == TicketStatus.NEW) status = TicketStatus.ASSIGNED;
        if (assignee == null && status == TicketStatus.ASSIGNED) status = TicketStatus.NEW;
        touch();
    }

    public void transitionTo(TicketStatus next) {
        boolean allowed = (status == TicketStatus.NEW && (next == TicketStatus.ASSIGNED || next == TicketStatus.CANCELLED))
                || (status == TicketStatus.ASSIGNED && (next == TicketStatus.IN_PROGRESS || next == TicketStatus.NEW || next == TicketStatus.CANCELLED))
                || (status == TicketStatus.IN_PROGRESS && (next == TicketStatus.WAITING || next == TicketStatus.RESOLVED || next == TicketStatus.ASSIGNED || next == TicketStatus.CANCELLED))
                || (status == TicketStatus.WAITING && (next == TicketStatus.IN_PROGRESS || next == TicketStatus.RESOLVED || next == TicketStatus.CANCELLED))
                || (status == TicketStatus.RESOLVED && (next == TicketStatus.CLOSED || next == TicketStatus.IN_PROGRESS));
        if (!allowed) throw new IllegalStateException("Cannot move a ticket from " + status + " to " + next + ".");
        this.status = next;
        this.resolvedAt = next == TicketStatus.RESOLVED ? LocalDateTime.now() : null;
        touch();
    }

    private void touch() { this.updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public String getTicketKey() { return ticketKey; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketCategory getCategory() { return category; }
    public TicketPriority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public String getRequester() { return requester; }
    public String getRequesterEmail() { return requesterEmail; }
    public boolean isDemoSample() { return demoSample; }
    public String getAssignee() { return assignee; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getDueAt() { return dueAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
}
