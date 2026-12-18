package com.university.queue.repository;

import com.university.queue.domain.QueueCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface QueueCounterRepository extends JpaRepository<QueueCounter, LocalDate> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from QueueCounter c where c.queueDate = :date")
    Optional<QueueCounter> findForUpdate(@Param("date") LocalDate date);
}
