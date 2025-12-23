package com.coursework.footballTransfer.exceptions;

import com.networknt.schema.ValidationMessage;
import lombok.Getter;

import java.util.Set;
import java.util.stream.Collectors;

@Getter
public class JsonSchemaValidationException extends RuntimeException {

    private final Set<ValidationMessage> validationErrors;

    public JsonSchemaValidationException(String message, Set<ValidationMessage> validationErrors) {
        super(message + ": " + buildErrorMessage(validationErrors));
        this.validationErrors = validationErrors;
    }

    private static String buildErrorMessage(Set<ValidationMessage> errors) {
        return errors.stream()
                .map(ValidationMessage::getMessage)
                .collect(Collectors.joining("; "));
    }
}
