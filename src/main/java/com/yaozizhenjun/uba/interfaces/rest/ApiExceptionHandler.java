package com.yaozizhenjun.uba.interfaces.rest;

import com.yaozizhenjun.uba.shared.exception.PermissionContextUnavailableException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleIllegalArgument(IllegalArgumentException exception) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", "BAD_REQUEST");
        body.put("message", exception.getMessage());
        return body;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", "VALIDATION_FAILED");
        Map<String, String> fields = new LinkedHashMap<String, String>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            fields.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        body.put("fields", fields);
        return body;
    }

    @ExceptionHandler(PermissionContextUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> handlePermissionContextUnavailable(
            PermissionContextUnavailableException exception) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", "PERMISSION_CONTEXT_UNAVAILABLE");
        body.put("message", exception.getMessage());
        return body;
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleOptimisticLocking(OptimisticLockingFailureException exception) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", "ROW_PERMISSION_CONCURRENT_MODIFICATION");
        body.put("message", "Row permission configuration was modified concurrently; retry the operation");
        return body;
    }
}
