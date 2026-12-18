package com.university.queue.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterTicketRequest(
        @NotNull(message = "Select a student") Long studentId,
        @Size(max = 255, message = "Note is too long") String notes
) {
}
