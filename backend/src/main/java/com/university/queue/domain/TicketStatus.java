package com.university.queue.domain;

/** Lifecycle of a queue ticket. */
public enum TicketStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public boolean isActive() {
        return this == WAITING || this == IN_PROGRESS;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }
}
