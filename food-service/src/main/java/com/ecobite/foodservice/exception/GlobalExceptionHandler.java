package com.ecobite.foodservice.exception;

import com.ecobite.foodservice.exception.FoodExceptions.ClaimNotFoundException;
import com.ecobite.foodservice.exception.FoodExceptions.DonorNotFoundException;
import com.ecobite.foodservice.exception.FoodExceptions.DonorNotVerifiedException;
import com.ecobite.foodservice.exception.FoodExceptions.FoodExpiredException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotAvailableException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotFoundException;
import com.ecobite.foodservice.exception.FoodExceptions.ServiceUnavailableException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Extends ResponseEntityExceptionHandler so Spring MVC's own errors (bad JSON, wrong method, unknown
 * path, bad enum in ?category=...) also come out as ErrorResponse instead of ProblemDetail.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({ListingNotFoundException.class, ClaimNotFoundException.class, DonorNotFoundException.class})
    ResponseEntity<ErrorResponse> notFound(RuntimeException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(FoodExpiredException.class)
    ResponseEntity<ErrorResponse> gone(FoodExpiredException e) {
        return build(HttpStatus.GONE, e.getMessage());
    }

    @ExceptionHandler(ListingNotAvailableException.class)
    ResponseEntity<ErrorResponse> conflict(ListingNotAvailableException e) {
        return build(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DonorNotVerifiedException.class)
    ResponseEntity<ErrorResponse> forbidden(DonorNotVerifiedException e) {
        return build(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    ResponseEntity<ErrorResponse> unavailable(ServiceUnavailableException e) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    /** Concurrent edit/delete of the same listing (claim races are translated earlier, in ClaimService). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErrorResponse> concurrentModification(OptimisticLockingFailureException e) {
        return build(HttpStatus.CONFLICT, "The listing was modified by someone else, please retry");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected(Exception e) {
        log.error("Unexpected error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return handleExceptionInternal(ex, ProblemDetail.forStatusAndDetail(status, message), headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        String message = body instanceof ProblemDetail pd && pd.getDetail() != null
                ? pd.getDetail()
                : HttpStatus.valueOf(statusCode.value()).getReasonPhrase();
        return ResponseEntity.status(statusCode).headers(headers)
                .body(new ErrorResponse(statusCode.value(), message, LocalDateTime.now()));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message, LocalDateTime.now()));
    }
}
