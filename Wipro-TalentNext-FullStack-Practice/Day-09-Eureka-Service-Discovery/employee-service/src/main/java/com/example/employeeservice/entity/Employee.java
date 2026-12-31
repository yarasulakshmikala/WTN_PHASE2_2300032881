package com.example.employeeservice.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String designation;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal salary;

    @Column(nullable = false)
    private Long departmentId;

    protected Employee() {
    }

    public Employee(String name, String email, String designation, BigDecimal salary, Long departmentId) {
        this.name = name;
        this.email = email;
        this.designation = designation;
        this.salary = salary;
        this.departmentId = departmentId;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDesignation() { return designation; }
    public BigDecimal getSalary() { return salary; }
    public Long getDepartmentId() { return departmentId; }

    public void update(String name, String email, String designation, BigDecimal salary, Long departmentId) {
        this.name = name;
        this.email = email;
        this.designation = designation;
        this.salary = salary;
        this.departmentId = departmentId;
    }
}
