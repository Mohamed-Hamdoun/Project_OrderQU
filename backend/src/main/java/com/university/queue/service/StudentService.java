package com.university.queue.service;

import com.university.queue.dto.PageResponse;
import com.university.queue.dto.StudentOption;
import com.university.queue.dto.StudentRequest;
import com.university.queue.dto.StudentResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {

    PageResponse<StudentResponse> list(String search, Pageable pageable);

    StudentResponse get(Long id);

    List<StudentOption> options(String query);

    StudentResponse create(StudentRequest request);

    StudentResponse update(Long id, StudentRequest request);

    void delete(Long id);
}
