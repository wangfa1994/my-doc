package com.mydoc.common.result;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 业务 API 全局异常处理：统一包装为 Result，避免各 controller 自行拼响应格式。
 * 仅作用于 com.mydoc 下的业务控制器，框架端点保持默认格式。
 */
@RestControllerAdvice(basePackages = "com.mydoc")
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception exception) {
        return Result.failure(500, "internal server error");
    }
}
