package com.wipro.talentnext.courses.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses", uniqueConstraints = @UniqueConstraint(name = "uk_course_code", columnNames = "course_code"))
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "course_name", nullable = false, length = 140)
    private String courseName;
    @Column(name = "course_code", nullable = false, length = 30)
    private String courseCode;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private int credits;
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Enrollment> enrollments = new ArrayList<>();

    protected Course() {
    }

    public Course(String courseName, String courseCode, String description, int credits) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.description = description;
        this.credits = credits;
    }

    public Long getId() { return id; }
    public String getCourseName() { return courseName; }
    public String getCourseCode() { return courseCode; }
    public String getDescription() { return description; }
    public int getCredits() { return credits; }
    public void update(String courseName, String courseCode, String description, int credits) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.description = description;
        this.credits = credits;
    }
}
