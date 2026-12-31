package com.example.studentrestadvanced.exception;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long studentId) {
        super("Student with ID " + studentId + " was not found");
    }
}
