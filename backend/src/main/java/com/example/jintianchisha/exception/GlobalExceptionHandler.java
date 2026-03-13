package com.example.jintianchisha.exception;

import com.example.jintianchisha.common.ApiResponse;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
/**
 * 统一异常处理器。
 *
 * <p>目标是让前端始终拿到统一的 ApiResponse 结构，
 * 避免出现一部分接口返回 JSON、一部分接口直接抛默认错误页。</p>
 */
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBizException(BizException exception) {
        return ApiResponse.fail(400, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleValidationException(MethodArgumentNotValidException exception) {
        // 这里只取第一条校验错误，前端提示更直接，也避免一次性返回太多冗余信息。
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("参数校验失败");
        return ApiResponse.fail(400, message);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ApiResponse<Void> handleDuplicateKeyException(DuplicateKeyException exception) {
        return ApiResponse.fail(400, "数据已存在，请勿重复提交");
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        // 最外层兜底，避免未处理异常直接向前端暴露 HTML 错误页。
        return ApiResponse.fail(500, exception.getMessage());
    }
}
