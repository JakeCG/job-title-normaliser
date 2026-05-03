package com.example.normaliser.exception.handler;

import com.example.normaliser.exception.ErrorResponse;
import com.example.normaliser.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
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
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
		log.warn("Illegal Argument Exception: {}", ex.getMessage());
		
		return ResponseEntity
					.badRequest()
					.body(error(
							BAD_REQUEST.value(),
							"Bad Request",
							ex.getMessage()
					));
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
		log.warn("Validation Exception: {}", ex.getMessage());
		
		String message = ex.getBindingResult()
								.getAllErrors()
								.stream()
								.findFirst()
								.map(DefaultMessageSourceResolvable::getDefaultMessage)
								.orElse("Validation failed");
		
		return ResponseEntity
					.badRequest()
					.body(error(
							BAD_REQUEST.value(),
							"Validation Error",
							message
					   ));
	}
	
	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex) {
		log.warn("Not Found Exception: {}", ex.getMessage());
		
		return ResponseEntity
						.status(404)
						.body(error(
							404,
							"Not Found",
							ex.getMessage()
					   ));
	}
	
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
		if (ex.getStatusCode().is5xxServerError()) {
			log.error("Response Status Exception", ex);
		} else {
			log.warn("Response Status Exception: {}, {}", ex.getStatusCode(), ex.getMessage());
		}
		
		int status = ex.getStatusCode().value();
		
		return ResponseEntity
					.status(ex.getStatusCode())
					.body(error(
							status,
							ex.getStatusCode().toString(),
							ex.getReason() != null ? ex.getReason() : "Unexpected error"
					   ));
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
		log.error("Unhandled Exception", ex);
		
		return ResponseEntity
					.status(500)
					.body(error(
							500,
							"Internal Server Error",
							"An unexpected error occurred"
					));
	}
	
	private ErrorResponse error(int status, String error, String message) {
		return new ErrorResponse(Instant.now(), status, error, message);
	}
}