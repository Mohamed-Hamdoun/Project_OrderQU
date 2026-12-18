package com.university.queue.controller;

import com.university.queue.domain.TicketStatus;
import com.university.queue.dto.PageResponse;
import com.university.queue.dto.QueueTicketResponse;
import com.university.queue.dto.RegisterTicketRequest;
import com.university.queue.dto.UpdateStatusRequest;
import com.university.queue.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Set;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private static final Set<String> SORTABLE =
            Set.of("queueNumber", "createdAt", "status", "queueDate");

    @Autowired
    private QueueService queueService;

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public QueueTicketResponse register(@Valid @RequestBody RegisterTicketRequest request) {
        return queueService.register(request);
    }

    @GetMapping("/tickets")
    public PageResponse<QueueTicketResponse> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "queueNumber,asc") String sort) {
        return queueService.list(status, date, search, Pageables.of(page, size, sort, SORTABLE, "queueNumber"));
    }

    @GetMapping("/tickets/{id}")
    public QueueTicketResponse get(@PathVariable Long id) {
        return queueService.get(id);
    }

    @GetMapping("/current")
    public ResponseEntity<QueueTicketResponse> current() {
        return queueService.current()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/call-next")
    public QueueTicketResponse callNext(Authentication authentication) {
        return queueService.callNext(authentication.getName());
    }

    @PatchMapping("/tickets/{id}/status")
    public QueueTicketResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody UpdateStatusRequest request,
                                            Authentication authentication) {
        return queueService.updateStatus(id, request.status(), request.notes(), authentication.getName());
    }

    @PostMapping("/tickets/{id}/cancel")
    public QueueTicketResponse cancel(@PathVariable Long id,
                                      @RequestBody(required = false) UpdateStatusRequest request,
                                      Authentication authentication) {
        String reason = request == null ? null : request.notes();
        return queueService.cancel(id, reason, authentication.getName());
    }
}
