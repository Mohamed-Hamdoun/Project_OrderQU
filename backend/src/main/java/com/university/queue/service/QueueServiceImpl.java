package com.university.queue.service;

import com.university.queue.domain.QueueCounter;
import com.university.queue.domain.QueueTicket;
import com.university.queue.domain.Student;
import com.university.queue.domain.TicketStatus;
import com.university.queue.dto.PageResponse;
import com.university.queue.dto.QueueTicketResponse;
import com.university.queue.dto.RegisterTicketRequest;
import com.university.queue.exception.BusinessRuleException;
import com.university.queue.exception.NotFoundException;
import com.university.queue.repository.QueueCounterRepository;
import com.university.queue.repository.QueueTicketRepository;
import com.university.queue.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class QueueServiceImpl implements QueueService {

    private static final int ACTIVE_FLAG = 1;

    @Autowired
    private QueueTicketRepository queueTicketRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private QueueCounterRepository queueCounterRepository;

    @Override
    @Transactional
    public QueueTicketResponse register(RegisterTicketRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));

        Optional<QueueTicket> existingTicket = queueTicketRepository.findByStudentIdAndActiveFlag(student.getId(), ACTIVE_FLAG);
        if (existingTicket.isPresent()) {
            QueueTicket ticket = existingTicket.get();
            throw new BusinessRuleException("This student already has an active ticket (#"
                    + ticket.getQueueNumber() + ", " + getStatusText(ticket.getStatus())
                    + "). Complete or cancel it before registering again.");
        }

        LocalDate today = LocalDate.now();
        int queueNumber = getNextQueueNumber(today);

        QueueTicket ticket = new QueueTicket();
        ticket.setQueueNumber(queueNumber);
        ticket.setQueueDate(today);
        ticket.setStudent(student);
        ticket.setStatus(TicketStatus.WAITING);
        ticket.setNotes(request.notes());
        ticket.setCreatedAt(Instant.now());

        QueueTicket savedTicket = queueTicketRepository.save(ticket);
        long peopleAhead = queueTicketRepository.countAhead(today, TicketStatus.WAITING, queueNumber);
        return QueueTicketResponse.from(savedTicket, peopleAhead);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<QueueTicketResponse> list(TicketStatus status, LocalDate date, String search, Pageable pageable) {
        String text = search == null ? "" : search.trim();
        Integer number = text.matches("\\d{1,6}") ? Integer.valueOf(text) : null;
        return PageResponse.of(
                queueTicketRepository.search(status, date, number, getPattern(text), pageable),
                QueueTicketResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public QueueTicketResponse get(Long id) {
        return QueueTicketResponse.from(findTicketById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QueueTicketResponse> current() {
        LocalDate today = LocalDate.now();
        Optional<QueueTicket> inProgressTicket =
                queueTicketRepository.findFirstByStatusAndQueueDateOrderByQueueNumberAsc(TicketStatus.IN_PROGRESS, today);
        if (inProgressTicket.isPresent()) {
            return Optional.of(QueueTicketResponse.from(inProgressTicket.get(), 0L));
        }

        return queueTicketRepository.findFirstByQueueDateAndStatusOrderByCalledAtDesc(today, TicketStatus.COMPLETED)
                .map(QueueTicketResponse::from);
    }

    @Override
    @Transactional
    public QueueTicketResponse callNext(String servedBy) {
        LocalDate today = LocalDate.now();

        Optional<QueueTicket> busyTicket =
                queueTicketRepository.findFirstByStatusAndQueueDateOrderByQueueNumberAsc(TicketStatus.IN_PROGRESS, today);
        if (busyTicket.isPresent()) {
            throw new BusinessRuleException("Ticket #" + busyTicket.get().getQueueNumber()
                    + " is still in progress. Complete or cancel it before calling the next student.");
        }

        QueueTicket nextTicket = queueTicketRepository.findFirstByStatusAndQueueDateOrderByQueueNumberAsc(TicketStatus.WAITING, today)
                .orElseThrow(() -> new BusinessRuleException("No students are waiting in today's queue."));

        nextTicket.setStatus(TicketStatus.IN_PROGRESS);
        nextTicket.setCalledAt(Instant.now());
        nextTicket.setServedBy(servedBy);
        return QueueTicketResponse.from(queueTicketRepository.save(nextTicket), 0L);
    }

    @Override
    @Transactional
    public QueueTicketResponse cancel(Long id, String reason, String staff) {
        QueueTicket ticket = findTicketById(id);
        if (ticket.getStatus().isTerminal()) {
            throw new BusinessRuleException("Ticket #" + ticket.getQueueNumber() + " is already "
                    + getStatusText(ticket.getStatus()) + ".");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setClosedAt(Instant.now());
        if (ticket.getServedBy() == null) {
            ticket.setServedBy(staff);
        }
        if (reason != null && !reason.isBlank()) {
            ticket.setNotes(reason.trim());
        }

        return QueueTicketResponse.from(queueTicketRepository.save(ticket), 0L);
    }

    @Override
    @Transactional
    public QueueTicketResponse updateStatus(Long id, TicketStatus target, String notes, String staff) {
        QueueTicket ticket = findTicketById(id);
        TicketStatus currentStatus = ticket.getStatus();

        if (target == null) {
            throw new BusinessRuleException("Status is required.");
        }
        if (currentStatus.isTerminal()) {
            throw new BusinessRuleException("Ticket #" + ticket.getQueueNumber() + " is already "
                    + getStatusText(currentStatus) + " and cannot be changed.");
        }
        if (target == TicketStatus.WAITING) {
            throw new BusinessRuleException("A ticket cannot be moved back to Waiting.");
        }
        if (currentStatus == TicketStatus.WAITING && target == TicketStatus.COMPLETED) {
            throw new BusinessRuleException("Call the student first, then mark the payment as completed.");
        }

        Instant now = Instant.now();
        if (target == TicketStatus.IN_PROGRESS) {
            LocalDate today = LocalDate.now();
            Optional<QueueTicket> busyTicket = queueTicketRepository
                    .findFirstByStatusAndQueueDateOrderByQueueNumberAsc(TicketStatus.IN_PROGRESS, today);
            if (busyTicket.isPresent() && !busyTicket.get().getId().equals(ticket.getId())) {
                throw new BusinessRuleException("Ticket #" + busyTicket.get().getQueueNumber()
                        + " is already in progress.");
            }
            ticket.setStatus(TicketStatus.IN_PROGRESS);
            if (ticket.getCalledAt() == null) {
                ticket.setCalledAt(now);
            }
            ticket.setServedBy(staff);
        } else if (target == TicketStatus.COMPLETED) {
            ticket.setStatus(TicketStatus.COMPLETED);
            ticket.setClosedAt(now);
            if (ticket.getCalledAt() == null) {
                ticket.setCalledAt(now);
            }
            if (ticket.getServedBy() == null) {
                ticket.setServedBy(staff);
            }
        } else if (target == TicketStatus.CANCELLED) {
            ticket.setStatus(TicketStatus.CANCELLED);
            ticket.setClosedAt(now);
        } else {
            throw new BusinessRuleException("Unsupported status: " + target);
        }

        if (notes != null && !notes.isBlank()) {
            ticket.setNotes(notes.trim());
        }
        return QueueTicketResponse.from(queueTicketRepository.save(ticket), 0L);
    }

    private QueueTicket findTicketById(Long id) {
        return queueTicketRepository.findByIdWithStudent(id)
                .orElseThrow(() -> new NotFoundException("Queue ticket not found: " + id));
    }

    private int getNextQueueNumber(LocalDate date) {
        QueueCounter counter = queueCounterRepository.findForUpdate(date)
                .orElseGet(() -> queueCounterRepository.save(new QueueCounter(date, 0)));
        counter.setLastNumber(counter.getLastNumber() + 1);
        queueCounterRepository.save(counter);
        return counter.getLastNumber();
    }

    private String getPattern(String search) {
        String query = search == null ? "" : search.trim().toLowerCase();
        return "%" + query + "%";
    }

    private String getStatusText(TicketStatus status) {
        if (status == TicketStatus.WAITING) {
            return "waiting";
        }
        if (status == TicketStatus.IN_PROGRESS) {
            return "in progress";
        }
        if (status == TicketStatus.COMPLETED) {
            return "completed";
        }
        return "cancelled";
    }
}
