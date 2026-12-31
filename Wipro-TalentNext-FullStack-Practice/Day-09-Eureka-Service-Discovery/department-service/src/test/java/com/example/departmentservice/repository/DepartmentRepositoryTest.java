package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Department;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class DepartmentRepositoryTest {
    @Autowired
    private DepartmentRepository repository;

    @Test
    void savesAndLoadsDepartment() {
        Department department = repository.saveAndFlush(new Department("Engineering", "Builds products"));

        assertEquals("Engineering", repository.findById(department.getId()).orElseThrow().getName());
        assertEquals("Builds products", repository.findAll().getFirst().getDescription());
    }
}
