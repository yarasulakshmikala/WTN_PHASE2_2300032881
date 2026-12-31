package com.wipro.talentnext.courses.exception;

public class DuplicateEnrollmentException extends RuntimeException {
    public DuplicateEnrollmentException(Long course, Long student) {
        super("Student " + student + " is already enrolled in course " + course);
    }
}
