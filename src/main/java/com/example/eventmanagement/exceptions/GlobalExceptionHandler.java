package com.example.eventmanagement.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/** Централизованно перехватывает исключения приложения и преобразует их в HTTP-ответы. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ApiError(
            int status,
            String error,
            String message,
            LocalDateTime timestamp
    ) {}

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status, String message) {
        ApiError body = new ApiError(
                status.value(),
                status.getReasonPhrase(),
                message,
                LocalDateTime.now()
        );
        return ResponseEntity.status(status).body(body);
    }

    // Бизнес-конфликты (например, повторный check-in) преобразуются в HTTP 409 Conflict.
    @ExceptionHandler({
            TicketAlreadyUsedException.class,
            DuplicateRegistrationException.class,
            EventCapacityExceededException.class,
            InvalidEventStateException.class,
            EventNotPublishedException.class,
            ParticipantEmailAlreadyExistsException.class
    })
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Отсутствующие сущности преобразуются в HTTP 404 Not Found.
    @ExceptionHandler({
            EventNotFoundException.class,
            ParticipantNotFoundException.class,
            RegistrationNotFoundException.class,
            TicketNotFoundException.class,
            TicketTypeNotFoundException.class,
            VenueNotFoundException.class
    })
    public ResponseEntity<ApiError> handleNotFound(RuntimeException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Некорректные аргументы и данные запроса возвращаются клиенту как HTTP 400 Bad Request.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleBadRequest(
            IllegalArgumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex) {
        // Stream API: stream() открывает поток ошибок валидации,
        // findFirst() берёт первую ошибку, map() формирует текст сообщения,
        // orElse() задаёт сообщение по умолчанию, если ошибок в списке нет.
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Validation failed");

        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }
}
