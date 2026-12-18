package com.university.queue.dto;

import com.university.queue.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateStatusRequest(
        @NotNull(message = "Status is required") TicketStatus status,
        @Size(max = 255, message = "Note is too long") String notes
) {
}
