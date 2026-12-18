package com.university.queue.dto;

import com.university.queue.domain.Admin;

public record AdminResponse(Long id, String username, String fullName, String role) {
    public static AdminResponse from(Admin a) {
        return new AdminResponse(a.getId(), a.getUsername(), a.getFullName(), a.getRole());
    }
}
