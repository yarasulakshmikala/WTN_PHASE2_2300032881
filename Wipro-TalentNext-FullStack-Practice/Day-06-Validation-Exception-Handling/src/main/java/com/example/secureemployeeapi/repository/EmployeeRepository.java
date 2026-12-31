package com.example.secureemployeeapi.repository;

import com.example.secureemployeeapi.entity.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartmentIgnoreCaseOrderByNameAsc(String department);

    List<Employee> findByDesignationIgnoreCaseOrderByNameAsc(String designation);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
