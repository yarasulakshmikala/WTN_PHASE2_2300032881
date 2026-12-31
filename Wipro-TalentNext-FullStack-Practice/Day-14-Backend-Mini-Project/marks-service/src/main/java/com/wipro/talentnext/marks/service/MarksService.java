package com.wipro.talentnext.marks.service;

import com.wipro.talentnext.marks.api.*;
import com.wipro.talentnext.marks.client.CourseServiceClient;
import com.wipro.talentnext.marks.client.StudentServiceClient;
import com.wipro.talentnext.marks.domain.Mark;
import com.wipro.talentnext.marks.exception.InvalidMarksException;
import com.wipro.talentnext.marks.exception.MarkNotFoundException;
import com.wipro.talentnext.marks.exception.RemoteResourceNotFoundException;
import com.wipro.talentnext.marks.messaging.MarksEventPublisher;
import com.wipro.talentnext.marks.repository.MarkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MarksService {
    private final MarkRepository repository;
    private final StudentServiceClient students;
    private final CourseServiceClient courses;
    private final MarksEventPublisher publisher;

    public MarksService(MarkRepository repository, StudentServiceClient students,
                        CourseServiceClient courses, MarksEventPublisher publisher) {
        this.repository = repository;
        this.students = students;
        this.courses = courses;
        this.publisher = publisher;
    }

    @Transactional
    public MarkResponse create(MarksRequest request) {
        validateReferences(request.studentId(), request.courseId());
        validateMarks(request.marksObtained(), request.maximumMarks());
        Mark saved = repository.save(new Mark(request.studentId(), request.courseId(), request.subject().trim(),
                request.marksObtained(), request.maximumMarks(), grade(percent(request.marksObtained(), request.maximumMarks()))));
        publisher.publish(saved);
        return MarkResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> byStudent(Long id) {
        students.findStudent(id);
        return repository.findByStudentIdOrderByCourseIdAscSubjectAsc(id).stream().map(MarkResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> byCourse(Long id) {
        courses.findCourse(id);
        return repository.findByCourseIdOrderByStudentIdAscSubjectAsc(id).stream().map(MarkResponse::from).toList();
    }

    @Transactional
    public MarkResponse update(Long id, MarksRequest request) {
        Mark mark = repository.findById(id).orElseThrow(() -> new MarkNotFoundException(id));
        validateReferences(request.studentId(), request.courseId());
        validateMarks(request.marksObtained(), request.maximumMarks());
        if (!mark.getStudentId().equals(request.studentId()) || !mark.getCourseId().equals(request.courseId())
                || !mark.getSubject().equals(request.subject().trim())) {
            throw new InvalidMarksException("Student, course, and subject cannot be changed when updating a mark");
        }
        mark.update(request.marksObtained(), request.maximumMarks(),
                grade(percent(request.marksObtained(), request.maximumMarks())));
        return MarkResponse.from(repository.save(mark));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(repository.findById(id).orElseThrow(() -> new MarkNotFoundException(id)));
    }

    @Transactional(readOnly = true)
    public MarksSummary summary(Long studentId) {
        students.findStudent(studentId);
        List<Mark> rows = repository.findByStudentIdOrderByCourseIdAscSubjectAsc(studentId);
        BigDecimal obtained = rows.stream().map(Mark::getMarksObtained).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal maximum = rows.stream().map(Mark::getMaximumMarks).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal percentage = maximum.signum() == 0 ? BigDecimal.ZERO : percent(obtained, maximum);
        return new MarksSummary(studentId, obtained, maximum, percentage, grade(percentage),
                rows.stream().map(MarkResponse::from).toList());
    }

    private void validateReferences(Long studentId, Long courseId) {
        try {
            students.findStudent(studentId);
            courses.findCourse(courseId);
        } catch (RemoteResourceNotFoundException ex) {
            throw ex;
        }
    }

    private void validateMarks(BigDecimal obtained, BigDecimal maximum) {
        if (obtained.signum() < 0 || maximum.signum() <= 0 || obtained.compareTo(maximum) > 0) {
            throw new InvalidMarksException("Marks obtained must be between zero and maximum marks");
        }
    }

    private BigDecimal percent(BigDecimal obtained, BigDecimal maximum) {
        return obtained.multiply(BigDecimal.valueOf(100)).divide(maximum, 2, RoundingMode.HALF_UP);
    }

    private String grade(BigDecimal percentage) {
        if (percentage.compareTo(BigDecimal.valueOf(90)) >= 0) return "A";
        if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) return "B";
        if (percentage.compareTo(BigDecimal.valueOf(70)) >= 0) return "C";
        if (percentage.compareTo(BigDecimal.valueOf(60)) >= 0) return "D";
        return "F";
    }
}
