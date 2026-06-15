package com.drone.exception;

import com.drone.entity.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理参数绑定异常
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        logger.error("参数绑定异常: {}, URL: {}", e.getMessage(), request.getRequestURI());
        String message = e.getFieldError() != null ? e.getFieldError().getDefaultMessage() : "参数错误";
        return Result.error(Result.CODE_BAD_REQUEST, message);
    } // 处理参数绑定异常，返回400错误和具体的错误消息。

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        logger.error("非法参数异常: {}, URL: {}", e.getMessage(), request.getRequestURI());
        return Result.error(Result.CODE_BAD_REQUEST, e.getMessage());
    } // 处理非法参数异常，返回400错误和异常消息。

    /**
     * 处理所有其他异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        logger.error("系统异常: {}, URL: {}", e.getMessage(), request.getRequestURI(), e);
        return Result.error("系统繁忙，请稍后重试");
    } // 处理所有其他异常，返回500错误和通用错误消息。
}
