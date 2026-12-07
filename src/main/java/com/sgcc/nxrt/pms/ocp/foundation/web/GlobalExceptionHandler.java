package com.sgcc.nxrt.pms.ocp.foundation.web;

import com.sgcc.nxrt.pms.ocp.foundation.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理：统一响应结构，同时给出真实 HTTP 状态。
 *
 * <p>它只做三件事：把异常翻译成标准 {@link Result}、选用合适的状态码、把堆栈留在日志里。
 * 如果没有这个类，Spring Boot 会走默认错误页（字段结构不同），且未捕获异常可能把内部信息暴露给调用方。</p>
 *
 * <p>约定：参数错误 400、业务参数不合法 422、状态冲突 409、未登录 401、未知异常 500。</p>
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.sgcc.nxrt.pms.ocp.foundation")
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest().body(Result.error(400, fieldMessages(e.getBindingResult().getFieldErrors())));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBindException(BindException e) {
        return ResponseEntity.badRequest().body(Result.error(400, fieldMessages(e.getBindingResult().getFieldErrors())));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", message);
        return ResponseEntity.badRequest().body(Result.error(400, message));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("参数不合法: {}", e.getMessage());
        return ResponseEntity.unprocessableEntity().body(Result.error(422, e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Result<Void>> handleIllegalState(IllegalStateException e) {
        log.warn("状态冲突: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Result.error(409, e.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<Void>> handleResponseStatus(ResponseStatusException e) {
        HttpStatus status = e.getStatus();
        if (status == HttpStatus.UNAUTHORIZED) {
            return ResponseEntity.status(status)
                    .body(Result.businessError(status.value(), "LOGIN_REQUIRED", e.getReason()));
        }
        return ResponseEntity.status(status).body(Result.error(status.value(), e.getReason()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        log.error("系统异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "系统繁忙，请稍后重试"));
    }

    private String fieldMessages(List<FieldError> errors) {
        return errors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
    }
}
