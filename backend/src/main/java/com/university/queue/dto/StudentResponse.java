package com.university.queue.dto;

import com.university.queue.domain.Student;

import java.time.Instant;

public record StudentResponse(
        Long id,
        String universityId,
        String fullName,
        String phone,
        String email,
        String department,
        Integer academicYear,
        Instant createdAt,
        Instant updatedAt
) {
    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getUniversityId(), s.getFullName(), s.getPhone(),
                s.getEmail(), s.getDepartment(), s.getAcademicYear(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
