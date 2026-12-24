package com.anaskhaloul.nexusdesk.service;

import com.anaskhaloul.nexusdesk.api.ApiModels.*;
import com.anaskhaloul.nexusdesk.domain.*;
import com.anaskhaloul.nexusdesk.repository.ActivityRepository;
import com.anaskhaloul.nexusdesk.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketService {
    private static final List<TicketStatus> FINAL_STATES = java.util.Arrays.asList(TicketStatus.CLOSED, TicketStatus.CANCELLED, TicketStatus.RESOLVED);
    private final TicketRepository tickets;
    private final ActivityRepository activities;
    public TicketService(TicketRepository tickets, ActivityRepository activities) { this.tickets = tickets; this.activities = activities; }

    @Transactional(readOnly = true)
    public DashboardView dashboard() {
        return dashboard(false);
    }

    @Transactional(readOnly = true)
    public DashboardView publicDemoDashboard() { return dashboard(true); }

    private DashboardView dashboard(boolean demoOnly) {
        DashboardView view = new DashboardView();
        long total = demoOnly ? tickets.countByDemoSampleTrue() : tickets.count();
        long closed = count(TicketStatus.CLOSED, demoOnly), cancelled = count(TicketStatus.CANCELLED, demoOnly), resolved = count(TicketStatus.RESOLVED, demoOnly);
        view.open = total - closed - cancelled - resolved;
        view.unassigned = count(TicketStatus.NEW, demoOnly);
        view.overdue = demoOnly ? tickets.countByDemoSampleTrueAndDueAtBeforeAndStatusNotIn(LocalDateTime.now(), FINAL_STATES) : tickets.countByDueAtBeforeAndStatusNotIn(LocalDateTime.now(), FINAL_STATES);
        view.createdToday = demoOnly ? tickets.countByDemoSampleTrueAndCreatedAtAfter(LocalDate.now().atStartOfDay()) : tickets.countByCreatedAtAfter(LocalDate.now().atStartOfDay());
        view.recent = (demoOnly ? tickets.findTop8ByDemoSampleTrueOrderByUpdatedAtDesc() : tickets.findTop8ByOrderByUpdatedAtDesc()).stream().map(t -> toView(t, false)).collect(Collectors.toList());
        return view;
    }

    private long count(TicketStatus status, boolean demoOnly) { return demoOnly ? tickets.countByDemoSampleTrueAndStatus(status) : tickets.countByStatus(status); }

    @Transactional(readOnly = true)
    public List<TicketView> search(TicketStatus status, String q) {
        String query = q == null || q.trim().isEmpty() ? null : q.trim();
        return tickets.search(status, query).stream().map(t -> toView(t, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketView> publicDemoSearch(TicketStatus status, String q) {
        String query = q == null || q.trim().isEmpty() ? null : q.trim();
        return tickets.searchPublicDemo(status, query).stream().map(t -> toView(t, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TicketView get(Long id) { return toView(requireTicket(id), true); }

    @Transactional
    public TicketView create(CreateTicketRequest request) {
        long next = tickets.findTopByOrderByIdDesc().map(Ticket::getId).orElse(0L) + 1;
        String key = String.format("NEX-%d-%04d", LocalDate.now().getYear(), next);
        Ticket ticket = tickets.save(new Ticket(key, request.title.trim(), request.description.trim(), request.category,
                request.priority, request.requester.trim(), request.requesterEmail.trim(), null, LocalDateTime.now(), false));
        activities.save(new TicketActivity(ticket, ActivityType.CREATED, request.requester.trim(), "Request submitted to the service desk."));
        return toView(ticket, true);
    }

    @Transactional
    public TicketView updateStatus(Long id, UpdateStatusRequest request) {
        Ticket ticket = requireTicket(id);
        TicketStatus previous = ticket.getStatus();
        try { ticket.transitionTo(request.status); }
        catch (IllegalStateException exception) { throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage()); }
        activities.save(new TicketActivity(ticket, ActivityType.STATUS_CHANGED, request.actor.trim(), "Status changed from " + previous + " to " + request.status + "."));
        return toView(ticket, true);
    }

    @Transactional
    public TicketView assign(Long id, AssignRequest request) {
        Ticket ticket = requireTicket(id);
        String assignee = request.assignee == null || request.assignee.trim().isEmpty() ? null : request.assignee.trim();
        ticket.assign(assignee);
        activities.save(new TicketActivity(ticket, ActivityType.ASSIGNED, request.actor.trim(), assignee == null ? "Assignment removed." : "Assigned to " + assignee + "."));
        return toView(ticket, true);
    }

    @Transactional
    public TicketView comment(Long id, CommentRequest request) {
        Ticket ticket = requireTicket(id);
        activities.save(new TicketActivity(ticket, ActivityType.COMMENT, request.actor.trim(), request.message.trim()));
        return toView(ticket, true);
    }

    private Ticket requireTicket(Long id) { return tickets.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found.")); }
    private TicketView toView(Ticket ticket, boolean includeActivities) {
        TicketView view = new TicketView();
        view.id = ticket.getId(); view.ticketKey = ticket.getTicketKey(); view.title = ticket.getTitle(); view.description = ticket.getDescription();
        view.category = ticket.getCategory(); view.priority = ticket.getPriority(); view.status = ticket.getStatus();
        view.requester = ticket.getRequester(); view.requesterEmail = ticket.getRequesterEmail(); view.assignee = ticket.getAssignee();
        view.createdAt = ticket.getCreatedAt(); view.updatedAt = ticket.getUpdatedAt(); view.dueAt = ticket.getDueAt();
        if (includeActivities) view.activities = activities.findByTicketIdOrderByCreatedAtDesc(ticket.getId()).stream().map(this::toActivityView).collect(Collectors.toList());
        return view;
    }
    private ActivityView toActivityView(TicketActivity activity) {
        ActivityView view = new ActivityView(); view.id = activity.getId(); view.type = activity.getType(); view.actor = activity.getActor();
        view.message = activity.getMessage(); view.createdAt = activity.getCreatedAt(); return view;
    }
}
