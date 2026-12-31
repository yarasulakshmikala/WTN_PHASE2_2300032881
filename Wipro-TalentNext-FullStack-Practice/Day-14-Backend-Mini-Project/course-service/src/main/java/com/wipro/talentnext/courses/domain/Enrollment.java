package com.wipro.talentnext.courses.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "course_enrollments",
        uniqueConstraints = @UniqueConstraint(name = "uk_course_student", columnNames = {"course_id", "student_id"}))
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "enrolled_at", nullable = false)
    private Instant enrolledAt;

    protected Enrollment() {
    }

    public Enrollment(Course course, Long studentId) {
        this.course = course;
        this.studentId = studentId;
        this.enrolledAt = Instant.now();
    }

    public Long getId() { return id; }
    public Course getCourse() { return course; }
    public Long getStudentId() { return studentId; }
    public Instant getEnrolledAt() { return enrolledAt; }
}
