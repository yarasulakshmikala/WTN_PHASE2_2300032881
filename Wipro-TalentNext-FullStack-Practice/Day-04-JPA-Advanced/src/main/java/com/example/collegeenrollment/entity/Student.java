package com.example.collegeenrollment.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "profile_id", unique = true)
    private StudentProfile profile;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "student_course_enrollments",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    private Set<Course> courses = new LinkedHashSet<>();

    protected Student() {
    }

    public Student(String name, String email, Department department) {
        this.name = name;
        this.email = email;
        setDepartment(department);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        if (this.department == department) {
            return;
        }
        if (this.department != null) {
            this.department.removeStudentInternal(this);
        }
        this.department = department;
        if (department != null) {
            department.addStudentInternal(this);
        }
    }

    public StudentProfile getProfile() {
        return profile;
    }

    public void setProfile(StudentProfile profile) {
        if (this.profile == profile) {
            return;
        }
        if (this.profile != null) {
            this.profile.setStudentInternal(null);
        }
        this.profile = profile;
        if (profile != null) {
            profile.setStudentInternal(this);
        }
    }

    public Set<Course> getCourses() {
        return courses;
    }

    public void enrollIn(Course course) {
        if (courses.add(course)) {
            course.addStudent(this);
        }
    }

    public void removeCourse(Course course) {
        if (courses.remove(course)) {
            course.removeStudent(this);
        }
    }

    void addCourseInternal(Course course) {
        courses.add(course);
    }

    void removeCourseInternal(Course course) {
        courses.remove(course);
    }
}
