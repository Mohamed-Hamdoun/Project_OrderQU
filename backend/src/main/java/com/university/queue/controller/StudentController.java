package com.university.queue.controller;

import com.university.queue.dto.PageResponse;
import com.university.queue.dto.StudentOption;
import com.university.queue.dto.StudentRequest;
import com.university.queue.dto.StudentResponse;
import com.university.queue.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private static final Set<String> SORTABLE =
            Set.of("id", "universityId", "fullName", "department", "academicYear", "createdAt");

    @Autowired
    private StudentService studentService;

    @GetMapping
    public PageResponse<StudentResponse> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName,asc") String sort) {
        return studentService.list(search, Pageables.of(page, size, sort, SORTABLE, "fullName"));
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable Long id) {
        return studentService.get(id);
    }

    @GetMapping("/options")
    public List<StudentOption> options(@RequestParam(name = "q", required = false) String query) {
        return studentService.options(query);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }
}
