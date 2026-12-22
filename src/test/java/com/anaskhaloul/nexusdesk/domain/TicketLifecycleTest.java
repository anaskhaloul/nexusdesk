package com.anaskhaloul.nexusdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TicketLifecycleTest {
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 9, 30);

    @Test
    void constructorSetsInitialStatusAndPriorityBasedDueTime() {
        Ticket ticket = ticket(null);

        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertEquals(CREATED_AT.plusHours(TicketPriority.HIGH.getSlaHours()), ticket.getDueAt());
        assertNull(ticket.getAssignee());
    }

    @Test
    void assigningAndRemovingAnAssigneeUpdatesNewAndAssignedStates() {
        Ticket ticket = ticket(null);

        ticket.assign("Samira");
        assertEquals("Samira", ticket.getAssignee());
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());

        ticket.assign(null);
        assertNull(ticket.getAssignee());
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void validLifecycleCanResolveCloseAndReopen() {
        Ticket ticket = ticket("Youssef");

        ticket.transitionTo(TicketStatus.IN_PROGRESS);
        ticket.transitionTo(TicketStatus.WAITING);
        ticket.transitionTo(TicketStatus.IN_PROGRESS);
        ticket.transitionTo(TicketStatus.RESOLVED);
        assertNotNull(ticket.getResolvedAt());

        ticket.transitionTo(TicketStatus.IN_PROGRESS);
        assertNull(ticket.getResolvedAt());
        ticket.transitionTo(TicketStatus.RESOLVED);
        ticket.transitionTo(TicketStatus.CLOSED);
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void invalidLifecycleTransitionIsRejected() {
        Ticket ticket = ticket(null);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> ticket.transitionTo(TicketStatus.RESOLVED));

        assertEquals("Cannot move a ticket from NEW to RESOLVED.", error.getMessage());
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    private Ticket ticket(String assignee) {
        return new Ticket("NEX-2026-0001", "Wi-Fi outage", "Access point in B-204 is offline.",
                TicketCategory.NETWORK, TicketPriority.HIGH, "Amina", "amina@example.edu",
                assignee, CREATED_AT);
    }
}
