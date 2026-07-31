package banco.base.test.infrastructure.adapter.in.web;

import banco.base.test.domain.exception.InvalidStatusTransitionException;
import banco.base.test.domain.exception.PaymentNotFoundException;
import banco.base.test.shared.dto.response.ErrorResponse;
import banco.base.test.shared.messages.MessageCatalog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageCatalog messageCatalog;

    public GlobalExceptionHandler(MessageCatalog messageCatalog) {
        this.messageCatalog = messageCatalog;
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(PaymentNotFoundException exception) {
        log.warn("Payment not found: {}", exception.getMessage());
        return buildError(HttpStatus.NOT_FOUND, messageCatalog.get("errors", "payment_not_found"));
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTransition(InvalidStatusTransitionException exception) {
        log.warn("Invalid status transition: {}", exception.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, messageCatalog.get("errors", "invalid_status_transition"));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(OptimisticLockingFailureException exception) {
        log.warn("Optimistic locking conflict: {}", exception.getMessage());
        return buildError(HttpStatus.CONFLICT, messageCatalog.get("errors", "concurrent_update"));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException exception) {
        return buildError(HttpStatus.UNAUTHORIZED, messageCatalog.get("errors", "invalid_credentials"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return buildError(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        log.warn("Invalid argument: {}", exception.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception exception) {
        log.error("Unhandled exception", exception);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, messageCatalog.get("errors", "internal_server_error"));
    }

    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, String message) {
        ErrorResponse error = ErrorResponse.builder()
                .status(status.value())
                .message(message)
                .timestamp(Instant.now())
                .build();
        return ResponseEntity.status(status).body(error);
    }
}
