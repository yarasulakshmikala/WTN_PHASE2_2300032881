package com.wipro.talentnext.courses.exception;

public class RemoteStudentNotFoundException extends RuntimeException {
    public RemoteStudentNotFoundException(Long id) { super("Student " + id + " does not exist"); }
}
