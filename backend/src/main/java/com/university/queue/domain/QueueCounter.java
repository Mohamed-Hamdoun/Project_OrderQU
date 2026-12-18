package com.university.queue.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Daily counter that issues queue numbers. It is read with a pessimistic write lock so two
 * concurrent registrations can never receive the same number.
 */
@Entity
@Table(name = "queue_counters")
public class QueueCounter {

    @Id
    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @Column(name = "last_number", nullable = false)
    private Integer lastNumber;

    public QueueCounter() {
    }

    public QueueCounter(LocalDate queueDate, Integer lastNumber) {
        this.queueDate = queueDate;
        this.lastNumber = lastNumber;
    }

    public LocalDate getQueueDate() { return queueDate; }
    public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }
    public Integer getLastNumber() { return lastNumber; }
    public void setLastNumber(Integer lastNumber) { this.lastNumber = lastNumber; }
}
