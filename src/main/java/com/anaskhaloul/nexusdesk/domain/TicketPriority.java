package com.anaskhaloul.nexusdesk.domain;

public enum TicketPriority {
    URGENT(4), HIGH(8), NORMAL(24), LOW(48);
    private final int slaHours;
    TicketPriority(int slaHours) { this.slaHours = slaHours; }
    public int getSlaHours() { return slaHours; }
}
