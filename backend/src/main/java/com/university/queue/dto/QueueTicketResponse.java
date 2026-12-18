package com.university.queue.dto;

import com.university.queue.domain.QueueTicket;

import java.time.Instant;
import java.time.LocalDate;

public record QueueTicketResponse(
        Long id,
        Integer queueNumber,
        LocalDate queueDate,
        com.university.queue.domain.TicketStatus status,
        Long studentId,
        String universityId,
        String studentName,
        String department,
        String phone,
        Instant createdAt,
        Instant calledAt,
        Instant closedAt,
        String servedBy,
        String notes,
        Long waitingAhead
) {
    public static QueueTicketResponse from(QueueTicket t) {
        return from(t, null);
    }

    public static QueueTicketResponse from(QueueTicket t, Long waitingAhead) {
        return new QueueTicketResponse(
                t.getId(),
                t.getQueueNumber(),
                t.getQueueDate(),
                t.getStatus(),
                t.getStudent().getId(),
                t.getStudent().getUniversityId(),
                t.getStudent().getFullName(),
                t.getStudent().getDepartment(),
                t.getStudent().getPhone(),
                t.getCreatedAt(),
                t.getCalledAt(),
                t.getClosedAt(),
                t.getServedBy(),
                t.getNotes(),
                waitingAhead
        );
    }
}
