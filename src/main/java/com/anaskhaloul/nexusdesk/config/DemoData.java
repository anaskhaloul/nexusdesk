package com.anaskhaloul.nexusdesk.config;

import com.anaskhaloul.nexusdesk.domain.*;
import com.anaskhaloul.nexusdesk.repository.ActivityRepository;
import com.anaskhaloul.nexusdesk.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(name = "app.demo-seed", havingValue = "true")
public class DemoData implements CommandLineRunner {
    private final TicketRepository tickets; private final ActivityRepository activities;
    public DemoData(TicketRepository tickets, ActivityRepository activities) { this.tickets = tickets; this.activities = activities; }
    @Override @Transactional
    public void run(String... args) {
        if (tickets.count() > 0) return;
        LocalDateTime now = LocalDateTime.now();
        add("NEX-2026-0001", "Lecture hall projector is not connecting", "The HDMI input in room B-204 shows no signal before the 10:00 lecture.", TicketCategory.CLASSROOM, TicketPriority.HIGH, TicketStatus.IN_PROGRESS, "Yasmine El Amrani", "yasmine@example.edu", "Omar Bennani", now.minusHours(2), false);
        add("NEX-2026-0002", "Wi-Fi drops in the north wing", "Several students lose their connection between the library and the study rooms.", TicketCategory.NETWORK, TicketPriority.URGENT, TicketStatus.ASSIGNED, "Adam Idrissi", "adam@example.edu", "Sara Mansouri", now.minusHours(7), false);
        add("NEX-2026-0003", "Broken desk lamp in lab 3", "The third bench lamp flickers and smells warm. Please inspect before the next lab.", TicketCategory.FACILITIES, TicketPriority.NORMAL, TicketStatus.NEW, "Meryem Alaoui", "meryem@example.edu", null, now.minusHours(1), false);
        add("NEX-2026-0004", "Request access to data science workspace", "I joined the analytics club and need access to the shared project workspace.", TicketCategory.ACCESS, TicketPriority.LOW, TicketStatus.WAITING, "Mehdi Chraibi", "mehdi@example.edu", "Hiba Tazi", now.minusHours(12), false);
        add("NEX-2026-0005", "Reset account after phone replacement", "I replaced my phone and cannot approve the sign-in verification prompt.", TicketCategory.IT_SUPPORT, TicketPriority.HIGH, TicketStatus.RESOLVED, "Salma Rami", "salma@example.edu", "Omar Bennani", now.minusHours(9), true);
        add("NEX-2026-0006", "Door closer sticks at west entrance", "The door does not close fully unless pulled by hand.", TicketCategory.FACILITIES, TicketPriority.NORMAL, TicketStatus.ASSIGNED, "Amine Fassi", "amine@example.edu", "Youssef Kettani", now.minusHours(6), false);
    }
    private void add(String key, String title, String description, TicketCategory category, TicketPriority priority, TicketStatus status,
                     String requester, String email, String assignee, LocalDateTime created, boolean resolved) {
        Ticket ticket = new Ticket(key, title, description, category, priority, requester, email, assignee, created, true);
        if (status == TicketStatus.IN_PROGRESS) ticket.transitionTo(TicketStatus.IN_PROGRESS);
        if (status == TicketStatus.WAITING) { ticket.transitionTo(TicketStatus.IN_PROGRESS); ticket.transitionTo(TicketStatus.WAITING); }
        if (status == TicketStatus.RESOLVED) { ticket.transitionTo(TicketStatus.IN_PROGRESS); ticket.transitionTo(TicketStatus.RESOLVED); }
        tickets.save(ticket);
        activities.save(new TicketActivity(ticket, ActivityType.CREATED, requester, "Request submitted to the service desk."));
        if (assignee != null) activities.save(new TicketActivity(ticket, ActivityType.ASSIGNED, "NexusDesk", "Assigned to " + assignee + "."));
        if (status == TicketStatus.IN_PROGRESS) activities.save(new TicketActivity(ticket, ActivityType.STATUS_CHANGED, assignee, "Investigation started."));
        if (status == TicketStatus.WAITING) activities.save(new TicketActivity(ticket, ActivityType.STATUS_CHANGED, assignee, "Waiting for requester details."));
        if (resolved) activities.save(new TicketActivity(ticket, ActivityType.STATUS_CHANGED, assignee, "Access restored and verified with requester."));
    }
}
