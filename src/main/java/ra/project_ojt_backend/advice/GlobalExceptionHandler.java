package ra.project_ojt_backend.advice;

import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ra.project_ojt_backend.exception.BadRequestException;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.InsufficientStockException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.response.ApiResponse;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ApiResponse.<Map<String, String>>builder()
                .status(400)
                .message("Lỗi nhập dữ liệu")
                .data(errors)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleBadRequestException(BadRequestException ex) {
        return ApiResponse.<Object>builder()
                .status(400)
                .message(ex.getMessage())
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Object> handConflictException(ConflictException ex) {
        return ApiResponse.<Object>builder()
                .status(409)
                .message(ex.getMessage())
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Object> handResourceNotFoundException(ResourceNotFoundException ex) {
        return ApiResponse.<Object>builder()
                .status(404)
                .message(ex.getMessage())
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // lỗi khi truyền page, size, sort
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ApiResponse.<Object>builder()
                .status(400)
                .message("Lỗi dữ liệu đầu vào")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // lỗi khi truyền sai sort
    @ExceptionHandler(PropertyReferenceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handlePropertyReferenceException(PropertyReferenceException ex) {
        return ApiResponse.<Object>builder()
                .status(400)
                .message("Lỗi dữ liệu đầu vào")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // lỗi json
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        return ApiResponse.<Object>builder()
                .status(400)
                .message("Json sai cú pháp")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // lỗi số lượng đặt hàng nhiều hơn tồn kho
    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Object> handleInsufficientStockException(InsufficientStockException ex) {
        return ApiResponse.<Object>builder()
                .status(409)
                .message(ex.getMessage())
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // bắt lỗi chung
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Object> handleException(Exception ex) {
        return ApiResponse.<Object>builder()
                .status(500)
                .message("Lỗi hệ thống")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
