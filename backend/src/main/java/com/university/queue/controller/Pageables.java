package com.university.queue.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/** Builds a Pageable from request parameters, accepting only whitelisted sort fields. */
public final class Pageables {

    private Pageables() {
    }

    public static Pageable of(int page, int size, String sort, Set<String> allowed, String fallback) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        String property = fallback;
        Sort.Direction direction = Sort.Direction.ASC;

        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            String requested = parts[0].trim();
            if (allowed.contains(requested)) {
                property = requested;
                if (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())) {
                    direction = Sort.Direction.DESC;
                }
            }
        }

        return PageRequest.of(safePage, safeSize, Sort.by(direction, property));
    }
}
