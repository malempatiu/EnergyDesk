package com.server.energydesk.common.exception;

import com.server.energydesk.common.exception.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.warn("Request validation failed ({})", ex.getClass().getSimpleName());

        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Validation Failed.");

        ErrorDto errorDto = new ErrorDto(errorMessage, HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorDto> handleResourceAlreadyExistsException(ResourceAlreadyExistsException ex) {
        log.warn("Request conflicted with an existing resource ({})", ex.getClass().getSimpleName());
        return new ResponseEntity<>(
                new ErrorDto(ex.getMessage(), HttpStatus.CONFLICT.value()
                ), HttpStatus.CONFLICT);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorDto> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.warn("Requested resource was not found ({})", ex.getClass().getSimpleName());
        return new ResponseEntity<>(
                new ErrorDto(ex.getMessage(), HttpStatus.NOT_FOUND.value()
                ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorDto> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.warn("Request violated a data integrity constraint ({})", ex.getClass().getSimpleName());
        ErrorDto errorDto = new ErrorDto(
                "Request could not be completed because one or more data constraints were not satisfied.",
                HttpStatus.CONFLICT.value()
        );
        return new ResponseEntity<>(errorDto, HttpStatus.CONFLICT);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorDto> handleResourceConflictException(ResourceConflictException ex) {
        log.warn("Request conflicted with the current resource state ({})", ex.getClass().getSimpleName());
        ErrorDto errorDto = new ErrorDto(
                ex.getMessage(),
                HttpStatus.CONFLICT.value()
        );
        return new ResponseEntity<>(errorDto, HttpStatus.CONFLICT);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorDto> handleBadRequestException(BadRequestException ex) {
        log.warn("Request was rejected as invalid ({})", ex.getClass().getSimpleName());
        ErrorDto errorDto = new ErrorDto(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );
        return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorDto> handleOptimisticLockingException(ObjectOptimisticLockingFailureException ex) {
        log.warn("Request encountered an optimistic locking conflict ({})", ex.getClass().getSimpleName());

        ErrorDto errorDto = new ErrorDto(
                "This entity was modified by another request. Please reload and try again.",
                HttpStatus.CONFLICT.value()
        );

        return new ResponseEntity<>(errorDto, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleUnhandledException(Exception ex) {
        log.error("Unhandled exception while processing request", ex);
        return new ResponseEntity<>(
                new ErrorDto("An unexpected error occurred.", HttpStatus.INTERNAL_SERVER_ERROR.value()),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
