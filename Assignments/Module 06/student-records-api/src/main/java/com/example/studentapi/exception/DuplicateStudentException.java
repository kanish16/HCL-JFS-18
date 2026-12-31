package com.example.studentapi.exception;

public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String field, String value) {
        super("A student with " + field + " '" + value + "' already exists.");
    }
}
