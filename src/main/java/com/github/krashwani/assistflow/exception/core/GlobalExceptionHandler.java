package com.github.krashwani.assistflow.exception.core;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.github.krashwani.assistflow.exception.apiError.ApiException;
import com.github.krashwani.assistflow.exception.apiError.BadRequestException;
import com.github.krashwani.assistflow.exception.apiError.ResourceNotFoundException;
import com.github.krashwani.assistflow.exception.enums.ErrorCode;
import com.github.krashwani.assistflow.payload.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.lang.reflect.Field;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    @Value("${app.error.include-stack-trace:false}")
    private boolean includeStackTrace;

    @Value("${app.error.max-error-message-length:500}")
    private int maxErrorMessageLength;

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String TIMESTAMP_PATTERN = "yyyy-MM-dd HH:mm:ss";

    // ==================== Custom Application Exceptions ====================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Resource not found - CorrelationId: {}, Message: {}, Path: {}",
                correlationId, ex.getMessage(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                createErrorResponse(ex.getErrorCode(), ex.getMessage(), correlationId, request)
        );
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequest(
            BadRequestException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Bad request - CorrelationId: {}, Message: {}, Path: {}",
                correlationId, ex.getMessage(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                createErrorResponse(ex.getErrorCode(), ex.getMessage(), correlationId, request)
        );
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Object>> handleApiError(
            ApiException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("API exception - CorrelationId: {}, Message: {}, Status: {}, Path: {}",
                correlationId, ex.getMessage(), ex.getHttpStatus(), request.getRequestURI());

        return ResponseEntity.status(ex.getHttpStatus()).body(
                createErrorResponse(ex.getErrorCode(), ex.getMessage(), correlationId, request)
        );
    }

    // ==================== Security Exceptions ====================

//    @ExceptionHandler(AuthenticationException.class)
//    public ResponseEntity<ApiResponse<Object>> handleAuthenticationException(
//            AuthenticationException ex, HttpServletRequest request) {
//        String correlationId = getCorrelationId(request);
//
//        log.warn("Authentication failed - CorrelationId: {}, User: {}, Path: {}",
//                correlationId, getCurrentUser(), request.getRequestURI());
//
//        String message = isDevelopmentMode() ? ex.getMessage() : "Authentication failed";
//
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
//                createErrorResponse(ErrorCode.UNAUTHORIZED, message, correlationId, request)
//        );
//    }
//
//    @ExceptionHandler(BadCredentialsException.class)
//    public ResponseEntity<ApiResponse<Object>> handleBadCredentials(
//            BadCredentialsException ex, HttpServletRequest request) {
//        String correlationId = getCorrelationId(request);
//
//        log.warn("Bad credentials - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());
//
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
//                createErrorResponse(ErrorCode.UNAUTHORIZED, "Invalid credentials", correlationId, request)
//        );
//    }
//
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(
//            AccessDeniedException ex, HttpServletRequest request) {
//        String correlationId = getCorrelationId(request);
//
//        log.warn("Access denied - CorrelationId: {}, User: {}, Path: {}",
//                correlationId, getCurrentUser(), request.getRequestURI());
//
//        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
//                createErrorResponse(ErrorCode.FORBIDDEN, "Access denied", correlationId, request)
//        );
//    }

    // ==================== Validation Exceptions ====================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Validation failed - CorrelationId: {}, Path: {}, Errors: {}",
                correlationId, request.getRequestURI(), ex.getBindingResult().getErrorCount());

        List<String> messages = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String field = error.getField();
            String rejectedValue = sanitizeValue(error.getRejectedValue());
            String defaultMessage = error.getDefaultMessage();

            // Handle type conversion errors more gracefully
            if (defaultMessage != null && defaultMessage.contains("Failed to convert property value")) {
                String expectedType = extractExpectedType(defaultMessage, ex.getTarget().getClass(), field);
                messages.add(String.format("'%s': Invalid value '%s'. Expected type: %s",
                        field, rejectedValue, expectedType));
            } else {
                messages.add(String.format("'%s': %s (rejected value: '%s')", field, defaultMessage, rejectedValue));
            }
        });

        // Add global errors
        ex.getBindingResult().getGlobalErrors().forEach(error ->
                messages.add(error.getDefaultMessage()));

        String errorMessage = "Validation failed: " + String.join("; ", messages);
        errorMessage = truncateMessage(errorMessage);

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.VALIDATION_FAILED, errorMessage, correlationId, request)
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Constraint violation - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());

        String errorMessage = ex.getConstraintViolations().stream()
                .map(violation -> String.format("%s: %s (rejected value: '%s')",
                        violation.getPropertyPath(), violation.getMessage(),
                        sanitizeValue(violation.getInvalidValue())))
                .collect(Collectors.joining("; "));

        errorMessage = "Constraint violation: " + truncateMessage(errorMessage);

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.VALIDATION_FAILED, errorMessage, correlationId, request)
        );
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Object>> handleBindException(
            BindException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("BindException - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());

        Object target = ex.getTarget();
        Class<?> dtoClass = target != null ? target.getClass() : null;

        String message = ex.getFieldErrors().stream()
                .map(error -> {
                    String field = error.getField();
                    Object rejectedValue = error.getRejectedValue();
                    String defaultMessage = error.getDefaultMessage();

                    // Handle type conversion errors more gracefully
                    if (defaultMessage != null && defaultMessage.contains("Failed to convert property value")) {
                        String expectedType = extractExpectedType(defaultMessage, dtoClass, field);
                        return String.format("'%s': Invalid value '%s'. Expected type: %s",
                                field, sanitizeValue(rejectedValue), expectedType);
                    }

                    if (dtoClass != null) {
                        String enumMsg = getEnumValidationMessage(dtoClass, field, rejectedValue);
                        if (enumMsg != null) return enumMsg;
                    }

                    return String.format("'%s': %s (rejected value: '%s')",
                            field, defaultMessage, sanitizeValue(rejectedValue));
                })
                .collect(Collectors.joining("; "));

        message = "Validation failed: " + truncateMessage(message);

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.VALIDATION_FAILED, message, correlationId, request)
        );
    }

    // ==================== HTTP Related Exceptions ====================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleJsonParseError(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("JSON parse error - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());

        String message = "Invalid JSON format: please check your request body";

        Throwable rootCause = ex.getCause();
        if (rootCause instanceof InvalidFormatException ife) {
            message = handleInvalidFormatException(ife);
        } else if (rootCause != null && rootCause.getMessage() != null) {
            message = handleOtherJsonExceptions(rootCause.getMessage());
        }

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.BAD_REQUEST, message, correlationId, request)
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Type mismatch - CorrelationId: {}, Path: {}, Parameter: {}",
                correlationId, request.getRequestURI(), ex.getName());

        String expectedType = getSimpleTypeName(ex.getRequiredType());
        String message = String.format("'%s': Invalid value '%s'. Expected type: %s",
                ex.getName(), sanitizeValue(ex.getValue()), expectedType);

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.BAD_REQUEST, "Validation failed: " + message, correlationId, request)
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingParameter(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Missing parameter - CorrelationId: {}, Path: {}, Parameter: {}",
                correlationId, request.getRequestURI(), ex.getParameterName());

        String message = String.format("Missing required parameter: '%s' of type %s",
                ex.getParameterName(), ex.getParameterType());

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.BAD_REQUEST, message, correlationId, request)
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Method not supported - CorrelationId: {}, Path: {}, Method: {}",
                correlationId, request.getRequestURI(), ex.getMethod());

        String supportedMethods = ex.getSupportedMethods() != null ?
                String.join(", ", ex.getSupportedMethods()) : "N/A";

        String message = String.format("HTTP method '%s' not supported for this endpoint. Supported methods: %s",
                ex.getMethod(), supportedMethods);

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(
                createErrorResponse(ErrorCode.METHOD_NOT_ALLOWED, message, correlationId, request)
        );
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoHandlerFound(
            NoHandlerFoundException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("No handler found - CorrelationId: {}, Method: {}, URL: {}",
                correlationId, ex.getHttpMethod(), ex.getRequestURL());

        String message = String.format("Endpoint not found: %s %s", ex.getHttpMethod(), ex.getRequestURL());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                createErrorResponse(ErrorCode.NOT_FOUND, message, correlationId, request)
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Object>> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("File upload size exceeded - CorrelationId: {}, Path: {}, MaxSize: {}",
                correlationId, request.getRequestURI(), ex.getMaxUploadSize());

        String message = String.format("File upload size exceeded. Maximum allowed size: %d bytes",
                ex.getMaxUploadSize());

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(
                createErrorResponse(ErrorCode.PAYLOAD_TOO_LARGE, message, correlationId, request)
        );
    }

    // ==================== Database Exceptions ====================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.error("Data integrity violation - CorrelationId: {}, Path: {}",
                correlationId, request.getRequestURI(), ex);

        String message = "Data integrity violation";

        if (ex.getCause() instanceof SQLIntegrityConstraintViolationException) {
            String rootMessage = ex.getRootCause().getMessage();
            if (rootMessage != null) {
                if (rootMessage.toLowerCase().contains("duplicate entry")) {
                    message = "Duplicate entry: record already exists";
                } else if (rootMessage.toLowerCase().contains("foreign key constraint")) {
                    message = "Foreign key constraint violation: referenced record does not exist";
                } else if (rootMessage.toLowerCase().contains("cannot be null")) {
                    message = "Required field cannot be null";
                }
            }
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                createErrorResponse(ErrorCode.CONFLICT, message, correlationId, request)
        );
    }

    // ==================== System Exceptions ====================

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ApiResponse<Object>> handleTimeout(
            TimeoutException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.error("Request timeout - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());

        return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(
                createErrorResponse(ErrorCode.TIMEOUT, "Request timeout", correlationId, request)
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.warn("Illegal argument - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());

        String message = isDevelopmentMode() ? ex.getMessage() : "Invalid argument provided";

        return ResponseEntity.badRequest().body(
                createErrorResponse(ErrorCode.BAD_REQUEST, message, correlationId, request)
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalState(
            IllegalStateException ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.error("Illegal state - CorrelationId: {}, Path: {}", correlationId, request.getRequestURI());

        String message = isDevelopmentMode() ? ex.getMessage() : "Invalid operation state";

        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                createErrorResponse(ErrorCode.CONFLICT, message, correlationId, request)
        );
    }

    // ==================== Generic Exception Handler ====================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            Exception ex, HttpServletRequest request) {
        String correlationId = getCorrelationId(request);

        log.error("Unexpected error - CorrelationId: {}, Path: {}, Type: {}",
                correlationId, request.getRequestURI(), ex.getClass().getSimpleName(), ex);

        String message = isDevelopmentMode() ?
                truncateMessage(ex.getMessage()) : "An unexpected error occurred";

        ApiResponse<Object> response = createErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR, message, correlationId, request);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // ==================== Helper Methods ====================

    private ApiResponse<Object> createErrorResponse(ErrorCode errorCode, String message,
                                                    String correlationId, HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.failure(errorCode, message);
        return response;
    }

    private String getCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        return correlationId;
    }

    private boolean isDevelopmentMode() {
        return "dev".equalsIgnoreCase(activeProfile) || "development".equalsIgnoreCase(activeProfile);
    }

    private String getCurrentUser() {
        try {
            // This would typically get the user from SecurityContext
            // return SecurityContextHolder.getContext().getAuthentication().getName();
            return "unknown"; // Placeholder
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String sanitizeValue(Object value) {
        if (value == null) return "null";

        String stringValue = value.toString();

        // Remove potentially sensitive patterns
        stringValue = stringValue.replaceAll("(?i)(password|token|secret|key)=[^\\s,}]+", "$1=***");

        // Truncate long values
        if (stringValue.length() > 100) {
            stringValue = stringValue.substring(0, 97) + "...";
        }

        return stringValue;
    }

    private String truncateMessage(String message) {
        if (message == null) return "No message available";

        if (message.length() > maxErrorMessageLength) {
            return message.substring(0, maxErrorMessageLength - 3) + "...";
        }

        return message;
    }

    private String handleInvalidFormatException(InvalidFormatException ife) {
        List<JsonMappingException.Reference> path = ife.getPath();
        if (!path.isEmpty()) {
            JsonMappingException.Reference ref = path.get(path.size() - 1);
            String fieldName = ref.getFieldName();
            Object invalidValue = ife.getValue();
            Class<?> targetType = ife.getTargetType();

            if (targetType.isEnum()) {
                Object[] enumValues = targetType.getEnumConstants();
                String allowed = Arrays.stream(enumValues)
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
                return String.format(
                        "Invalid value '%s' for field '%s'. Expected one of: [%s]",
                        sanitizeValue(invalidValue), fieldName, allowed
                );
            } else {
                return String.format(
                        "Invalid value '%s' for field '%s'. Expected type: %s",
                        sanitizeValue(invalidValue), fieldName, targetType.getSimpleName()
                );
            }
        }
        return "Invalid JSON format: please check your request body";
    }

    private String handleOtherJsonExceptions(String causeMsg) {
        if (causeMsg.contains("Unrecognized field")) {
            return "Unknown field detected in request JSON: contains unsupported field names";
        } else if (causeMsg.contains("Cannot construct instance")) {
            return "Invalid object structure: nested object format is incorrect";
        } else if (causeMsg.contains("required")) {
            return "Missing required field: one or more mandatory fields are missing";
        }
        return "Invalid JSON format: please check your request body";
    }

    // Enum validation utility method (embedded)
    private String getEnumValidationMessage(Class<?> dtoClass, String fieldName, Object rejectedValue) {
        try {
            Field field = dtoClass.getDeclaredField(fieldName);
            field.setAccessible(true);
            Class<?> fieldType = field.getType();

            if (fieldType.isEnum()) {
                String allowed = Arrays.stream(fieldType.getEnumConstants())
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
                return String.format("Invalid value '%s' for '%s'. Expected: [%s]",
                        sanitizeValue(rejectedValue), fieldName, allowed);
            }
        } catch (NoSuchFieldException | SecurityException ignored) {
            // Field not found or not accessible, return null
        }
        return null;
    }

    private String extractExpectedType(String errorMessage) {
        return extractExpectedType(errorMessage, null, null);
    }

    private String extractExpectedType(String errorMessage, Class<?> dtoClass, String fieldName) {
        // First check if it's an enum field
        if (dtoClass != null && fieldName != null) {
            try {
                Field field = dtoClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                Class<?> fieldType = field.getType();

                if (fieldType.isEnum()) {
                    String allowed = Arrays.stream(fieldType.getEnumConstants())
                            .map(Object::toString)
                            .collect(Collectors.joining(", "));
                    return String.format("[%s]", allowed);
                }
            } catch (NoSuchFieldException | SecurityException ignored) {
                // Field not found or not accessible, continue with regular type extraction
            }
        }

        // Regular type extraction for non-enum types
        if (errorMessage.contains("to required type 'int'")) return "integer";
        if (errorMessage.contains("to required type 'long'")) return "long";
        if (errorMessage.contains("to required type 'double'")) return "decimal";
        if (errorMessage.contains("to required type 'float'")) return "decimal";
        if (errorMessage.contains("to required type 'boolean'")) return "boolean";
        if (errorMessage.contains("to required type 'java.time.LocalDate'")) return "date (yyyy-MM-dd)";
        if (errorMessage.contains("to required type 'java.time.LocalDateTime'")) return "datetime";
        if (errorMessage.contains("to required type 'java.util.UUID'")) return "UUID";

        // Extract class name from the error message
        int startIndex = errorMessage.indexOf("to required type '");
        if (startIndex != -1) {
            startIndex += 18; // length of "to required type '"
            int endIndex = errorMessage.indexOf("'", startIndex);
            if (endIndex != -1) {
                String fullType = errorMessage.substring(startIndex, endIndex);
                String simpleType = fullType.substring(fullType.lastIndexOf('.') + 1);

                // Check if the extracted type looks like an enum (if it contains uppercase and lowercase)
                if (simpleType.toLowerCase().contains("enum") ||
                        (Character.isLowerCase(simpleType.charAt(0)) && simpleType.chars().anyMatch(Character::isUpperCase))) {
                    // Try to get the actual enum class and values
                    try {
                        Class<?> enumClass = Class.forName(fullType);
                        if (enumClass.isEnum()) {
                            String allowed = Arrays.stream(enumClass.getEnumConstants())
                                    .map(Object::toString)
                                    .collect(Collectors.joining(", "));
                            return String.format("[%s]", allowed);
                        }
                    } catch (ClassNotFoundException ignored) {
                        // Class not found, fall back to simple type name
                    }
                }

                return simpleType.toLowerCase();
            }
        }

        return "valid format";
    }

    private String getSimpleTypeName(Class<?> type) {
        if (type == null) return "valid format";

        // Check if it's an enum first
        if (type.isEnum()) {
            String allowed = Arrays.stream(type.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            return String.format("[%s]", allowed);
        }

        String typeName = type.getSimpleName().toLowerCase();

        // Map common Java types to user-friendly names
        switch (typeName) {
            case "integer":
            case "int":
                return "integer";
            case "long":
                return "long";
            case "double":
            case "float":
                return "decimal";
            case "boolean":
                return "boolean (true/false)";
            case "localdate":
                return "date (yyyy-MM-dd)";
            case "localdatetime":
                return "datetime (yyyy-MM-ddTHH:mm:ss)";
            case "uuid":
                return "UUID";
            case "string":
                return "text";
            default:
                return typeName;
        }
    }
}