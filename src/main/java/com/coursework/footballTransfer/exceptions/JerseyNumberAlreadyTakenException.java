package com.coursework.footballTransfer.exceptions;

public class JerseyNumberAlreadyTakenException extends RuntimeException {
    public JerseyNumberAlreadyTakenException(String message) {
        super(message);
    }

    public JerseyNumberAlreadyTakenException(Integer number, String teamName) {
        super(String.format("Номер %d уже занят в команде '%s'", number, teamName));
    }
}