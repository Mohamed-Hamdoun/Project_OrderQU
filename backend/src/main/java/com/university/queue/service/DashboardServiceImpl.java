package com.university.queue.service;

import com.university.queue.domain.QueueTicket;
import com.university.queue.domain.TicketStatus;
import com.university.queue.dto.DashboardStats;
import com.university.queue.dto.DepartmentStat;
import com.university.queue.repository.QueueTicketRepository;
import com.university.queue.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private QueueTicketRepository queueTicketRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardStats stats() {
        LocalDate today = LocalDate.now();

        long totalStudents = studentRepository.count();
        long waiting = queueTicketRepository.countByStatus(TicketStatus.WAITING);
        long inProgress = queueTicketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long completed = queueTicketRepository.countByStatus(TicketStatus.COMPLETED);
        long cancelled = queueTicketRepository.countByStatus(TicketStatus.CANCELLED);

        Integer currentNumber = queueTicketRepository
                .findFirstByStatusAndQueueDateOrderByQueueNumberAsc(TicketStatus.IN_PROGRESS, today)
                .map(QueueTicket::getQueueNumber)
                .orElseGet(() -> queueTicketRepository
                        .findFirstByStatusAndQueueDateOrderByQueueNumberDesc(TicketStatus.COMPLETED, today)
                        .map(QueueTicket::getQueueNumber)
                        .orElse(null));

        long ticketsToday = queueTicketRepository.countByQueueDate(today);
        long completedToday = queueTicketRepository.countByQueueDateAndStatus(today, TicketStatus.COMPLETED);

        List<DepartmentStat> byDepartment = studentRepository.countByDepartment().stream()
                .map(row -> new DepartmentStat(row.getDepartment(), row.getTotal() == null ? 0L : row.getTotal()))
                .toList();

        return new DashboardStats(
                totalStudents,
                waiting,
                inProgress,
                completed,
                cancelled,
                currentNumber,
                ticketsToday,
                completedToday,
                getAverageServiceMinutes(today),
                byDepartment
        );
    }

    private double getAverageServiceMinutes(LocalDate day) {
        List<QueueTicket> closedToday = queueTicketRepository.findByQueueDateAndStatusAndCalledAtIsNotNull(day, TicketStatus.COMPLETED);
        if (closedToday.isEmpty()) {
            return 0.0;
        }

        long totalSeconds = 0;
        int counted = 0;
        for (QueueTicket ticket : closedToday) {
            Instant calledAt = ticket.getCalledAt();
            Instant closedAt = ticket.getClosedAt();
            if (calledAt != null && closedAt != null && !closedAt.isBefore(calledAt)) {
                totalSeconds += Duration.between(calledAt, closedAt).getSeconds();
                counted++;
            }
        }

        if (counted == 0) {
            return 0.0;
        }
        return Math.round((totalSeconds / 60.0 / counted) * 10.0) / 10.0;
    }
}
