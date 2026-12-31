package com.example.employeetesting.repository;

import com.example.employeetesting.entity.Employee;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Employee> findByDepartmentIgnoreCaseOrderByNameAsc(String department);

    List<Employee> findByDesignationIgnoreCaseOrderByNameAsc(String designation);

    List<Employee> findBySalaryGreaterThanOrderBySalaryDesc(BigDecimal salary);
}
