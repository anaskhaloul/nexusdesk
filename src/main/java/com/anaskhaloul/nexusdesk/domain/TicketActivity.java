package com.anaskhaloul.nexusdesk.domain;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_activities", indexes = @Index(name = "idx_activity_ticket_time", columnList = "ticket_id,created_at"))
public class TicketActivity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private ActivityType type;
    @Column(nullable = false, length = 90)
    private String actor;
    @Column(nullable = false, length = 500)
    private String message;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    protected TicketActivity() { }
    public TicketActivity(Ticket ticket, ActivityType type, String actor, String message) {
        this.ticket = ticket; this.type = type; this.actor = actor; this.message = message; this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public ActivityType getType() { return type; }
    public String getActor() { return actor; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
