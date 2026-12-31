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
    void savesAndFindsDepartment() {
        Department saved = repository.saveAndFlush(new Department("Engineering", "ENG", "Chennai"));

        assertEquals("Engineering", repository.findById(saved.getId()).orElseThrow().getDepartmentName());
        assertEquals(1, repository.findAll().size());
    }
}
