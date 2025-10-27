package unit.tdtasia.demo.utils.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import unit.tdtasia.demo.dto.reponse.ErrorResponse;
import unit.tdtasia.demo.utils.response.ApiResponse;
import unit.tdtasia.demo.utils.ApiErrorCode;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandle {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        String errorId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        log.warn("ErrorId={} Resource not found: {} {} - {}", errorId, request.getMethod(), request.getRequestURI(), ex.getMessage());

        ErrorResponse err = new ErrorResponse(now, ApiErrorCode.NOT_FOUND.getCode(), ApiErrorCode.NOT_FOUND.getDefaultMessage(), ex.getMessage(), request.getRequestURI(), errorId);
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.NOT_FOUND,
                err
        );
        return ResponseEntity.status(ApiErrorCode.NOT_FOUND.getCode()).header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Error-Id").header("X-Error-Id", errorId).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String errorId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        log.warn("ErrorId={} Validation failed: {} {} - {}", errorId, request.getMethod(), request.getRequestURI(), errors);

        ErrorResponse err = new ErrorResponse(now, ApiErrorCode.BAD_REQUEST.getCode(), ApiErrorCode.BAD_REQUEST.getDefaultMessage(), "Validation failed", request.getRequestURI(), errorId);
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.BAD_REQUEST,
                err);
        return ResponseEntity.status(ApiErrorCode.BAD_REQUEST.getCode()).header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Error-Id").header("X-Error-Id", errorId).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        String errorId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        log.warn("ErrorId={} Illegal argument: {} {} - {}", errorId, request.getMethod(), request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse err = new ErrorResponse(now, ApiErrorCode.BAD_REQUEST.getCode(), ApiErrorCode.BAD_REQUEST.getDefaultMessage(), ex.getMessage(), request.getRequestURI(), errorId);
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.BAD_REQUEST,
                err
        );
        return ResponseEntity.status(ApiErrorCode.BAD_REQUEST.getCode()).header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Error-Id").header("X-Error-Id", errorId).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleAllExceptions(Exception ex, HttpServletRequest request) {
        String errorId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        // Log full stacktrace with contextual info to help debugging
        log.error("ErrorId={} method={} path={} message={}", errorId, request.getMethod(), request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse err = new ErrorResponse(now, ApiErrorCode.INTERNAL_ERROR.getCode(), ApiErrorCode.INTERNAL_ERROR.getDefaultMessage(), "An unexpected error occurred", request.getRequestURI(), errorId);
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.INTERNAL_ERROR,
                err
        );

        return ResponseEntity.status(ApiErrorCode.INTERNAL_ERROR.getCode()).header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Error-Id").header("X-Error-Id", errorId).body(response);
    }
}
