package com.university.queue.dto;

import com.university.queue.domain.Student;

/** Small payload used by the "add to queue" search box. */
public record StudentOption(Long id, String universityId, String fullName, String department) {
    public static StudentOption from(Student s) {
        return new StudentOption(s.getId(), s.getUniversityId(), s.getFullName(), s.getDepartment());
    }
}
