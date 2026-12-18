package com.university.queue.service;

import com.university.queue.domain.TicketStatus;
import com.university.queue.dto.PageResponse;
import com.university.queue.dto.QueueTicketResponse;
import com.university.queue.dto.RegisterTicketRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

public interface QueueService {

    QueueTicketResponse register(RegisterTicketRequest request);

    PageResponse<QueueTicketResponse> list(TicketStatus status, LocalDate date, String search, Pageable pageable);

    QueueTicketResponse get(Long id);

    Optional<QueueTicketResponse> current();

    QueueTicketResponse callNext(String servedBy);

    QueueTicketResponse cancel(Long id, String reason, String staff);

    QueueTicketResponse updateStatus(Long id, TicketStatus target, String notes, String staff);
}
