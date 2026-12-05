package de.campusshop.cw1.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import de.campusshop.cw1.dto.ErrorResponse;
import de.campusshop.cw1.exception.DuplicateOrderException;
import de.campusshop.cw1.exception.OrderNotFoundException;
import de.campusshop.cw1.exception.StorageException;

/**
 * Maps exceptions to stable {@link ErrorResponse} bodies and the correct HTTP status codes
 * (Week 4: {@code @ControllerAdvice} / {@code @ExceptionHandler}).
 *
 * <p>TODO (student): add {@code @ExceptionHandler} methods that map:
 * <ul>
 *   <li>{@link MethodArgumentNotValidException} and {@link HttpMessageNotReadableException} → {@code 400};</li>
 *   <li>{@link OrderNotFoundException} → {@code 404};</li>
 *   <li>{@link DuplicateOrderException} → {@code 409};</li>
 *   <li>{@link StorageException} / any other exception → {@code 500}.</li>
 * </ul>
 * Each handler should return a stable {@link ErrorResponse} (code, message, timestamp).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> NotFound(OrderNotFoundException ex) {
        log.warn("Order not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("ORDER_NOT_FOUND", ex.getMessage()));
        }


    // 400 Validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> NotValid(MethodArgumentNotValidException ex){
        log.warn("Argument invalid");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("INVALID", ex.getMessage()));
    }

    // 404 no matching endpoints (added this as orderId not provided in a get order by id with no provided id returning 500 rather than 404)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> noResource(NoResourceFoundException ex){
        log.warn("No endpoint found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("NOT_FOUND", "NO ENDPOINT"));
    }

    // 400 malformed JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> isMalformed(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("MALFORMED", ex.getMessage()));
    }

    // 409 Duplicate
    @ExceptionHandler(DuplicateOrderException.class)
    public ResponseEntity<ErrorResponse> isDuplicated(DuplicateOrderException ex){
        log.warn("Duplicated Order");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("DUPLICATE", ex.getMessage()));
    }

    // 500 storage failures
    @ExceptionHandler(StorageException.class)
    public ResponseEntity<ErrorResponse> isFailure(StorageException ex){
        log.error("Storage Failure ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse("FAILURE", ex.getMessage()));
    }

    // 500 Other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> isException(Exception ex){
        log.error("Unknown Error occured ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse("FAILURE", "Unknown Error Occured"));
    }

}

