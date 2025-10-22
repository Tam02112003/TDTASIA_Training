package unit.tdtasia.demo.utils.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import unit.tdtasia.demo.utils.response.ApiResponse;
import unit.tdtasia.demo.utils.ApiErrorCode;
import java.util.HashMap;
import java.util.Map;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandle {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.NOT_FOUND,
                ex.getMessage(),
                null
        );
        return ResponseEntity.status(ApiErrorCode.NOT_FOUND.getCode()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.BAD_REQUEST,
                "Validation failed",
                errors);
        return ResponseEntity.status(ApiErrorCode.BAD_REQUEST.getCode()).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred",
                null);
        return ResponseEntity.status(ApiErrorCode.INTERNAL_ERROR.getCode()).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        ApiResponse<Object> response = new ApiResponse<>(
                ApiErrorCode.BAD_REQUEST,
                "Validation failed",
                ex.getMessage()
        );
        log.error("Validation error response: {}", response);
        return ResponseEntity.status(ApiErrorCode.BAD_REQUEST.getCode()).body(response);
    }

}
