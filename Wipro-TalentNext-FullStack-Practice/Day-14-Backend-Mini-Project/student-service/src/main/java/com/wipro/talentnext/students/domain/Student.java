package com.wipro.talentnext.students.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "students", uniqueConstraints = @UniqueConstraint(name = "uk_student_email", columnNames = "email"))
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 180)
    private String email;
    @Column(nullable = false, length = 100)
    private String department;
    @Column(length = 30)
    private String phone;
    private LocalDate dateOfBirth;

    protected Student() {
    }

    public Student(String name, String email, String department, String phone, LocalDate dateOfBirth) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getPhone() { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void update(String name, String email, String department, String phone, LocalDate dateOfBirth) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
    }
}
