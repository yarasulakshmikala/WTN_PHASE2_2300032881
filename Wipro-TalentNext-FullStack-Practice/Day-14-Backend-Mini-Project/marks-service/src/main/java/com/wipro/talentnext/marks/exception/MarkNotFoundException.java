package com.wipro.talentnext.marks.exception;

public class MarkNotFoundException extends RuntimeException {
    public MarkNotFoundException(Long id) { super("Mark record " + id + " was not found"); }
}
