package com.eventbooking.exception;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
@RestControllerAdvice public class GlobalExceptionHandler {
 @ExceptionHandler(BusinessException.class) ResponseEntity<ApiError> business(BusinessException ex,HttpServletRequest req){return error(ex.getStatus(),ex.getMessage(),req);}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ApiError> accessDenied(AccessDeniedException ex,HttpServletRequest req){return error(HttpStatus.FORBIDDEN,"You do not have permission to access this resource",req);}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex,HttpServletRequest req){String message=ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).distinct().collect(Collectors.joining("; "));return error(HttpStatus.BAD_REQUEST,message,req);}
 @ExceptionHandler(HttpMessageNotReadableException.class) ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException ex,HttpServletRequest req){return error(HttpStatus.BAD_REQUEST,"Request body is invalid or contains a value of the wrong type",req);}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class) ResponseEntity<ApiError> type(MethodArgumentTypeMismatchException ex,HttpServletRequest req){return error(HttpStatus.BAD_REQUEST,"Invalid value for "+ex.getName(),req);}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ApiError> integrity(DataIntegrityViolationException ex,HttpServletRequest req){return error(HttpStatus.CONFLICT,"The request conflicts with existing records",req);}
 @ExceptionHandler(Exception.class) ResponseEntity<ApiError> unexpected(Exception ex,HttpServletRequest req){return error(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred",req);}
 private ResponseEntity<ApiError> error(HttpStatus status,String message,HttpServletRequest req){return ResponseEntity.status(status).body(new ApiError(Instant.now(),status.value(),status.getReasonPhrase(),message,req.getRequestURI()));}
}
