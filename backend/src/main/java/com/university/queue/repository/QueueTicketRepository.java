package com.university.queue.repository;

import com.university.queue.domain.QueueTicket;
import com.university.queue.domain.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface QueueTicketRepository extends JpaRepository<QueueTicket, Long> {

    Optional<QueueTicket> findByIdAndActiveFlag(Long id, Integer activeFlag);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("delete from QueueTicket t where t.student.id = :studentId")
    void deleteByStudentId(@Param("studentId") Long studentId);

    boolean existsByStudentIdAndActiveFlag(Long studentId, Integer activeFlag);

    Optional<QueueTicket> findByStudentIdAndActiveFlag(Long studentId, Integer activeFlag);

    Optional<QueueTicket> findFirstByStatusAndQueueDateOrderByQueueNumberAsc(TicketStatus status, LocalDate queueDate);

    Optional<QueueTicket> findFirstByStatusAndQueueDateOrderByQueueNumberDesc(TicketStatus status, LocalDate queueDate);

    Optional<QueueTicket> findFirstByQueueDateAndStatusOrderByCalledAtDesc(LocalDate queueDate, TicketStatus status);

    long countByStatus(TicketStatus status);

    long countByQueueDate(LocalDate queueDate);

    long countByQueueDateAndStatus(LocalDate queueDate, TicketStatus status);

    long countByStatusAndClosedAtGreaterThanEqual(TicketStatus status, Instant from);

    List<QueueTicket> findByQueueDateAndStatusAndCalledAtIsNotNull(LocalDate queueDate, TicketStatus status);

    @Query("""
            select count(t) from QueueTicket t
            where t.queueDate = :date and t.status = :status and t.queueNumber < :number
            """)
    long countAhead(@Param("date") LocalDate date, @Param("status") TicketStatus status, @Param("number") Integer number);

    @Query("""
            select t from QueueTicket t join fetch t.student s
            where t.id = :id
            """)
    Optional<QueueTicket> findByIdWithStudent(@Param("id") Long id);

    @Query("""
            select t from QueueTicket t join fetch t.student s
            where (:status is null or t.status = :status)
              and (:date is null or t.queueDate = :date)
              and (:number is null or t.queueNumber = :number)
              and (lower(s.fullName) like :pattern
                   or lower(s.universityId) like :pattern
                   or s.phone like :pattern)
            """)
    Page<QueueTicket> search(@Param("status") TicketStatus status,
                             @Param("date") LocalDate date,
                             @Param("number") Integer number,
                             @Param("pattern") String pattern,
                             Pageable pageable);

    @Query("""
            select t from QueueTicket t join fetch t.student s
            where t.queueDate = :date and t.status in :statuses
            order by t.queueNumber asc
            """)
    List<QueueTicket> findByDateAndStatusIn(@Param("date") LocalDate date,
                                            @Param("statuses") Collection<TicketStatus> statuses);
}
