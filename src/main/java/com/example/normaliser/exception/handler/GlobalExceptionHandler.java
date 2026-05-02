package com.example.normaliser.exception.handler;

import com.example.normaliser.exception.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

/**
 * Global REST error handler.
 *
 * <p>All API errors are returned in a consistent {@link ErrorResponse} format:
 *
 * <pre>
 * {
 *   "timestamp": "...",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "No matching job title"
 * }
 * </pre>
 *
 * This replaces Spring Boot’s default error response structure.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
		
		return ResponseEntity
					   .badRequest()
					   .body(new ErrorResponse(
							   Instant.now(),
							   BAD_REQUEST.value(),
							   "Bad Request",
							   ex.getMessage()
					   ));
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
		
		String message = ex.getBindingResult()
								 .getAllErrors()
								 .getFirst()
								 .getDefaultMessage();
		
		return ResponseEntity
					   .badRequest()
					   .body(new ErrorResponse(
							   Instant.now(),
							   BAD_REQUEST.value(),
							   "Validation Error",
							   message
					   ));
	}
	
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
		
		int status = ex.getStatusCode().value();
		
		return ResponseEntity
					   .status(ex.getStatusCode())
					   .body(new ErrorResponse(
							   Instant.now(),
							   status,
							   status == 404 ? "Not Found" : "Error",
							   ex.getReason() != null ? ex.getReason() : "Unexpected error"
					   ));
	}
}