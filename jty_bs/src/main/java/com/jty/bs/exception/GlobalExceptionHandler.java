package com.jty.bs.exception;

import com.jty.bs.common.BusinessException;
import com.jty.bs.common.Result;
import com.jty.bs.common.ResultCode;
import com.jty.bs.exception.types.FileParseException;
import com.jty.bs.exception.types.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * Global exception handler — converts all exceptions to Result<T>.
 * Handles: business exceptions, validation errors, auth errors,
 * file errors, and a catch-all for unexpected exceptions.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---- Business Exceptions ----

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("BusinessException: [{}] {}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // ---- Auth Exceptions ----

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleUnauthorizedException(UnauthorizedException e) {
        log.warn("UnauthorizedException: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // ---- Validation Exceptions ----

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("BindException: {}", msg);
        return Result.error(ResultCode.BAD_REQUEST, msg);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("ConstraintViolationException: {}", msg);
        return Result.error(ResultCode.BAD_REQUEST, msg);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("MissingServletRequestParameterException: {}", e.getMessage());
        return Result.error(ResultCode.BAD_REQUEST, "缺少必要参数: " + e.getParameterName());
    }

    // ---- File Exceptions ----

    @ExceptionHandler(FileParseException.class)
    public Result<Void> handleFileParseException(FileParseException e) {
        log.warn("FileParseException: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        log.warn("MaxUploadSizeExceededException: {}", e.getMessage());
        return Result.error(ResultCode.BAD_REQUEST, "文件大小超过最大限制(20MB)");
    }

    // ---- AI Service Exceptions ----

    @ExceptionHandler(org.springframework.web.client.ResourceAccessException.class)
    public Result<Void> handleResourceAccessException(org.springframework.web.client.ResourceAccessException e) {
        log.error("AI API timeout or connection error: {}", e.getMessage());
        return Result.error(ResultCode.AI_SERVICE_ERROR, "AI服务连接超时，请稍后重试");
    }

    // ---- Catch-all ----

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("Unhandled exception: {}", e.getMessage(), e);
        return Result.error(ResultCode.INTERNAL_ERROR, "服务器内部错误");
    }
}
