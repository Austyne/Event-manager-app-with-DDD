package com.campus.eventmanager.shared.infrastructure.exception;



import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomIdException;
import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomNameException;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.user.domain.exceptions.*;
import com.campus.eventmanager.shared.domain.exceptions.UnauthenticatedUserException;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.nio.file.AccessDeniedException;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Helper method to create an ErrorResponse
    private ResponseEntity<ErrorResponse> createErrorResponseEntity(
            RuntimeException exception,
            WebRequest request,
            HttpStatus status
    ) {
        ErrorResponse error = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                exception.getMessage(),
                request.getDescription(false)
        );
        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler({
            InvalidFormatException.class,
            MethodArgumentNotValidException.class,      // Json body validation
            ConstraintViolationException.class,         // Request parameters validation
            MethodArgumentTypeMismatchException.class,   // When cannot convert a request parameter to object
            MissingServletRequestParameterException.class,
            IllegalArgumentException.class,
            InvalidEmailException.class,
            InvalidAccountStatusException.class,
            InvalidRoleException.class,
            InvalidUsernameException.class,
            UserNotFoundException.class,
            InvalidRoomIdException.class,
            InvalidRoomNameException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequestException(RuntimeException exception, WebRequest request) {
        return createErrorResponseEntity(exception, request, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
            BadCredentialsException.class,
            UnauthenticatedUserException.class
    })
    public ResponseEntity<ErrorResponse> handleAuthenticationException(RuntimeException exception, WebRequest request) {
        return createErrorResponseEntity(exception, request, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler({
            AccessDeniedException.class,
            IllegalStateException.class,
            UnauthorizedActionException.class
    })
    public ResponseEntity<ErrorResponse> handlerAuthorisationException(RuntimeException exception, WebRequest request) {
        return createErrorResponseEntity(exception, request, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({
            UsernameNotFoundException.class,
            RoomNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFoundException(RuntimeException exception, WebRequest request) {
        return createErrorResponseEntity(exception, request, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEntry(
            DataIntegrityViolationException exception,
            WebRequest request
    ) {
        // Clean message to hide the raw SQL error
        RuntimeException cleanException = new RuntimeException("Email or Username already exists");

        return createErrorResponseEntity(cleanException, request, HttpStatus.CONFLICT);
    }

    // Other exceptions
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleAllOtherExceptions(RuntimeException ex, WebRequest request) {
        return createErrorResponseEntity(ex, request, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
