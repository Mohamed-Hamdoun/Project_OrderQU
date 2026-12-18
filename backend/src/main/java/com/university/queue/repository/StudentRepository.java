package com.university.queue.repository;

import com.university.queue.domain.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUniversityId(String universityId);

    boolean existsByUniversityId(String universityId);

    boolean existsByUniversityIdAndIdNot(String universityId, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("""
            select s from Student s
            where lower(s.fullName) like :pattern
               or lower(s.universityId) like :pattern
               or lower(s.email) like :pattern
               or lower(s.department) like :pattern
               or s.phone like :pattern
            """)
    Page<Student> search(@Param("pattern") String pattern, Pageable pageable);

    @Query("""
            select s from Student s
            where lower(s.fullName) like :pattern
               or lower(s.universityId) like :pattern
            order by s.fullName asc
            """)
    List<Student> lookup(@Param("pattern") String pattern, Pageable pageable);

    @Query("select s.department as department, count(s) as total from Student s group by s.department order by count(s) desc")
    List<DepartmentCountView> countByDepartment();

    interface DepartmentCountView {
        String getDepartment();
        Long getTotal();
    }
}
