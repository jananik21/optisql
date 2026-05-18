package com.optisql.exception;

import com.optisql.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String CODE_VALIDATION = "VALIDATION_ERROR";
    public static final String CODE_INVALID_SQL = "INVALID_SQL";
    public static final String CODE_BUSINESS = "BUSINESS_ERROR";
    public static final String CODE_INTERNAL = "INTERNAL_ERROR";
    public static final String CODE_MALFORMED_JSON = "MALFORMED_JSON";
    public static final String CODE_UNSAFE_SQL = "UNSAFE_SQL";
    public static final String CODE_EXECUTION_PLAN = "EXECUTION_PLAN_ERROR";
    public static final String CODE_AI_OPTIMIZATION = "AI_OPTIMIZATION_ERROR";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.toList());
        ErrorResponse body = error(
                HttpStatus.BAD_REQUEST,
                CODE_VALIDATION,
                "One or more fields failed validation.",
                request.getRequestURI(),
                details);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.toList());
        ErrorResponse body = error(
                HttpStatus.BAD_REQUEST,
                CODE_VALIDATION,
                "Constraint validation failed.",
                request.getRequestURI(),
                details);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.debug("Malformed request body: {}", ex.getMessage());
        ErrorResponse body = error(
                HttpStatus.BAD_REQUEST,
                CODE_MALFORMED_JSON,
                "Request body is missing or not valid JSON.",
                request.getRequestURI(),
                List.of());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(AiOptimizationException.class)
    public ResponseEntity<ErrorResponse> handleAiOptimization(
            AiOptimizationException ex, HttpServletRequest request) {
        log.warn("AI optimization error at {}: {}", request.getRequestURI(), ex.getMessage());
        ErrorResponse body = error(
                HttpStatus.SERVICE_UNAVAILABLE,
                CODE_AI_OPTIMIZATION,
                safeMessage(ex),
                request.getRequestURI(),
                List.of());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @ExceptionHandler(ExecutionPlanException.class)
    public ResponseEntity<ErrorResponse> handleExecutionPlan(ExecutionPlanException ex, HttpServletRequest request) {
        HttpStatus status = isTimeoutMessage(ex.getMessage())
                ? HttpStatus.GATEWAY_TIMEOUT
                : HttpStatus.SERVICE_UNAVAILABLE;
        log.warn("Execution plan failure at {}: {}", request.getRequestURI(), ex.getMessage());
        ErrorResponse body = error(
                status,
                CODE_EXECUTION_PLAN,
                safeMessage(ex),
                request.getRequestURI(),
                List.of());
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(UnsafeSqlQueryException.class)
    public ResponseEntity<ErrorResponse> handleUnsafeSql(UnsafeSqlQueryException ex, HttpServletRequest request) {
        ErrorResponse body = error(
                HttpStatus.FORBIDDEN,
                CODE_UNSAFE_SQL,
                safeMessage(ex),
                request.getRequestURI(),
                List.of());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(SqlParseException.class)
    public ResponseEntity<ErrorResponse> handleInvalidSql(SqlParseException ex, HttpServletRequest request) {
        ErrorResponse body = error(
                HttpStatus.UNPROCESSABLE_ENTITY,
                CODE_INVALID_SQL,
                safeMessage(ex),
                request.getRequestURI(),
                List.of());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex, HttpServletRequest request) {
        ErrorResponse body = error(
                HttpStatus.BAD_REQUEST,
                CODE_BUSINESS,
                safeMessage(ex),
                request.getRequestURI(),
                List.of());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        ErrorResponse body = error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                CODE_INTERNAL,
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI(),
                List.of());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private static ErrorResponse error(
            HttpStatus status, String code, String message, String path, List<String> details) {
        return new ErrorResponse(Instant.now(), status.value(), code, status.getReasonPhrase(), message, path, details);
    }

    private static String safeMessage(Throwable ex) {
        String message = ex.getMessage();
        return message != null && !message.isBlank() ? message : ex.getClass().getSimpleName();
    }

    private static boolean isTimeoutMessage(String message) {
        return message != null && message.toLowerCase().contains("timed out");
    }
}
