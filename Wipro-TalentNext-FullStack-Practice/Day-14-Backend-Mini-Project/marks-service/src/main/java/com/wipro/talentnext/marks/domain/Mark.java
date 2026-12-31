package com.wipro.talentnext.marks.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(name = "uk_mark_student_course_subject",
        columnNames = {"student_id", "course_id", "subject"}))
public class Mark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(nullable = false, length = 120)
    private String subject;
    @Column(name = "marks_obtained", nullable = false, precision = 7, scale = 2)
    private BigDecimal marksObtained;
    @Column(name = "maximum_marks", nullable = false, precision = 7, scale = 2)
    private BigDecimal maximumMarks;
    @Column(nullable = false, length = 2)
    private String grade;

    protected Mark() {
    }

    public Mark(Long studentId, Long courseId, String subject, BigDecimal marksObtained,
                BigDecimal maximumMarks, String grade) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.subject = subject;
        update(marksObtained, maximumMarks, grade);
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Long getCourseId() { return courseId; }
    public String getSubject() { return subject; }
    public BigDecimal getMarksObtained() { return marksObtained; }
    public BigDecimal getMaximumMarks() { return maximumMarks; }
    public String getGrade() { return grade; }
    public void update(BigDecimal obtained, BigDecimal maximum, String grade) {
        this.marksObtained = obtained;
        this.maximumMarks = maximum;
        this.grade = grade;
    }
}
