package com.university.queue.dto;

import jakarta.validation.constraints.*;

public record StudentRequest(

        @NotBlank(message = "University ID is required")
        @Pattern(regexp = "^[A-Za-z0-9-]{4,20}$",
                message = "University ID must be 4-20 characters: letters, digits or dashes")
        String universityId,

        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 120, message = "Full name must be between 3 and 120 characters")
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^\\+?[0-9\\s-]{8,20}$", message = "Enter a valid phone number")
        String phone,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 120, message = "Email is too long")
        String email,

        @NotBlank(message = "Department is required")
        @Size(max = 60, message = "Department is too long")
        String department,

        @NotNull(message = "Academic year is required")
        @Min(value = 1, message = "Academic year must be between 1 and 6")
        @Max(value = 6, message = "Academic year must be between 1 and 6")
        Integer academicYear
) {
}
