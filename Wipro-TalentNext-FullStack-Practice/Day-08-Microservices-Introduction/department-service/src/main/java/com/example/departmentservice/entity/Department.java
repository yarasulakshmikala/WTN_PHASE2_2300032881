package com.example.departmentservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "departments")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String departmentName;

    @Column(nullable = false, unique = true, length = 30)
    private String departmentCode;

    @Column(nullable = false, length = 100)
    private String location;

    protected Department() {
    }

    public Department(String departmentName, String departmentCode, String location) {
        this.departmentName = departmentName;
        this.departmentCode = departmentCode;
        this.location = location;
    }

    public Long getId() { return id; }
    public String getDepartmentName() { return departmentName; }
    public String getDepartmentCode() { return departmentCode; }
    public String getLocation() { return location; }
    public void update(String departmentName, String departmentCode, String location) {
        this.departmentName = departmentName;
        this.departmentCode = departmentCode;
        this.location = location;
    }
}
