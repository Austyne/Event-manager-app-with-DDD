package com.campus.eventmanager.shared.domain.exceptions;


public class UnauthenticatedUserException extends RuntimeException {
    public UnauthenticatedUserException(String message) {
        super(message);
    }
}
