package com.wipro.talentnext.courses.exception;

public class DuplicateCourseException extends RuntimeException {
    public DuplicateCourseException(String code) { super("Course code " + code + " already exists"); }
}
