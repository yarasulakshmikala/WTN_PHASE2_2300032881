package com.wipro.talentnext.students.exception;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(Long id) {
        super("Student " + id + " was not found");
    }
}
