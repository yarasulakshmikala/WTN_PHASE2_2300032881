package com.wipro.talentnext.students.service;

import com.wipro.talentnext.students.api.StudentRequest;
import com.wipro.talentnext.students.api.StudentResponse;
import com.wipro.talentnext.students.domain.Student;
import com.wipro.talentnext.students.exception.DuplicateStudentEmailException;
import com.wipro.talentnext.students.exception.StudentNotFoundException;
import com.wipro.talentnext.students.messaging.StudentEventPublisher;
import com.wipro.talentnext.students.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repository;
    private final StudentEventPublisher eventPublisher;

    public StudentService(StudentRepository repository, StudentEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateStudentEmailException(request.email());
        }
        Student saved = repository.save(new Student(request.name().trim(), request.email().trim(),
                request.department().trim(), request.phone(), request.dateOfBirth()));
        eventPublisher.publish(saved);
        return StudentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> search(String name, String email, String department) {
        return repository.search(blankToNull(name), blankToNull(email), blankToNull(department))
                .stream().map(StudentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return StudentResponse.from(find(id));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = find(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateStudentEmailException(request.email());
        }
        student.update(request.name().trim(), request.email().trim(), request.department().trim(),
                request.phone(), request.dateOfBirth());
        return StudentResponse.from(repository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Student find(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
