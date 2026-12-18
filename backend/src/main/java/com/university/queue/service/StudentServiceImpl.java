package com.university.queue.service;

import com.university.queue.domain.Student;
import com.university.queue.dto.PageResponse;
import com.university.queue.dto.StudentOption;
import com.university.queue.dto.StudentRequest;
import com.university.queue.dto.StudentResponse;
import com.university.queue.exception.BusinessRuleException;
import com.university.queue.exception.NotFoundException;
import com.university.queue.repository.QueueTicketRepository;
import com.university.queue.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private static final int ACTIVE_FLAG = 1;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private QueueTicketRepository queueTicketRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> list(String search, Pageable pageable) {
        return PageResponse.of(studentRepository.search(getPattern(search), pageable), StudentResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return StudentResponse.from(findStudentById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentOption> options(String query) {
        return studentRepository.lookup(getPattern(query), PageRequest.of(0, 10)).stream()
                .map(StudentOption::from)
                .toList();
    }

    @Override
    @Transactional
    public StudentResponse create(StudentRequest request) {
        String universityId = request.universityId().trim();
        String email = request.email().trim().toLowerCase();

        if (studentRepository.existsByUniversityId(universityId)) {
            throw new BusinessRuleException("University ID " + universityId + " is already registered.");
        }
        if (studentRepository.existsByEmail(email)) {
            throw new BusinessRuleException("Email " + email + " is already registered.");
        }

        Student student = new Student();
        applyRequest(student, request, universityId, email);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudentById(id);
        String universityId = request.universityId().trim();
        String email = request.email().trim().toLowerCase();

        if (studentRepository.existsByUniversityIdAndIdNot(universityId, id)) {
            throw new BusinessRuleException("University ID " + universityId + " is already registered to another student.");
        }
        if (studentRepository.existsByEmailAndIdNot(email, id)) {
            throw new BusinessRuleException("Email " + email + " is already registered to another student.");
        }

        applyRequest(student, request, universityId, email);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Student student = findStudentById(id);
        if (queueTicketRepository.existsByStudentIdAndActiveFlag(id, ACTIVE_FLAG)) {
            throw new BusinessRuleException(
                    "This student has an active queue ticket. Complete or cancel it before deleting the student.");
        }
        queueTicketRepository.deleteByStudentId(id);
        studentRepository.delete(student);
    }

    private Student findStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found: " + id));
    }

    private void applyRequest(Student student, StudentRequest request, String universityId, String email) {
        student.setUniversityId(universityId);
        student.setFullName(request.fullName().trim());
        student.setPhone(request.phone().trim());
        student.setEmail(email);
        student.setDepartment(request.department().trim());
        student.setAcademicYear(request.academicYear());
    }

    private String getPattern(String search) {
        String query = search == null ? "" : search.trim().toLowerCase();
        return "%" + query + "%";
    }
}
