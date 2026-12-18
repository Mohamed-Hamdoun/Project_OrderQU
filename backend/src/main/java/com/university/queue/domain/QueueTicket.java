package com.university.queue.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

/**
 * One place in the payment queue.
 *
 * <p>{@code activeFlag} is 1 while the ticket is WAITING or IN_PROGRESS and NULL once it is
 * COMPLETED or CANCELLED. Together with the unique key {@code uk_student_active}
 * (student_id, active_flag) the database itself refuses a second active ticket for the same
 * student, because MySQL and H2 both allow several NULLs in a unique index.
 */
@Entity
@Table(name = "queue_tickets", uniqueConstraints = {
        @UniqueConstraint(name = "uk_queue_day_number", columnNames = {"queue_date", "queue_number"}),
        @UniqueConstraint(name = "uk_student_active", columnNames = {"student_id", "active_flag"})
}, indexes = {
        @Index(name = "idx_queue_status_date", columnList = "status,queue_date")
})
public class QueueTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "queue_number", nullable = false)
    private Integer queueNumber;

    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_queue_tickets_student"))
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TicketStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "called_at")
    private Instant calledAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "served_by", length = 120)
    private String servedBy;

    @Column(name = "notes", length = 255)
    private String notes;

    @Column(name = "active_flag")
    private Integer activeFlag;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        this.activeFlag = status != null && status.isActive() ? 1 : null;
    }

    @PreUpdate
    void onUpdate() {
        this.activeFlag = status != null && status.isActive() ? 1 : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getQueueNumber() { return queueNumber; }
    public void setQueueNumber(Integer queueNumber) { this.queueNumber = queueNumber; }
    public LocalDate getQueueDate() { return queueDate; }
    public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getCalledAt() { return calledAt; }
    public void setCalledAt(Instant calledAt) { this.calledAt = calledAt; }
    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }
    public String getServedBy() { return servedBy; }
    public void setServedBy(String servedBy) { this.servedBy = servedBy; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Integer getActiveFlag() { return activeFlag; }
    public void setActiveFlag(Integer activeFlag) { this.activeFlag = activeFlag; }
}
