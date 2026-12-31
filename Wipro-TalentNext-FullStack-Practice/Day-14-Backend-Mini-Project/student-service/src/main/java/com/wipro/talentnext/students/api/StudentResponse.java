package com.wipro.talentnext.students.api;

import com.wipro.talentnext.students.domain.Student;
import java.time.LocalDate;

public record StudentResponse(Long id, String name, String email, String department,
                              String phone, LocalDate dateOfBirth) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getEmail(),
                student.getDepartment(), student.getPhone(), student.getDateOfBirth());
    }
}
