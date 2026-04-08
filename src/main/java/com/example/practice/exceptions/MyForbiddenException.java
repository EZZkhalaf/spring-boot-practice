package com.example.practice.exceptions;

public class MyForbiddenException extends RuntimeException {
    public MyForbiddenException(String message) {
        super(message);
    }
}
