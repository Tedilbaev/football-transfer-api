package com.coursework.footballTransfer.exceptions;

public class TeamNotActiveException extends RuntimeException {
    public TeamNotActiveException(String message) {
        super(message);
    }
}
