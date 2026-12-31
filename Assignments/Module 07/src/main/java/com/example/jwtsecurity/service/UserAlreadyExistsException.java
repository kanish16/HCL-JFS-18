package com.example.jwtsecurity.service;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException() {
        super("Username is already registered");
    }
}
