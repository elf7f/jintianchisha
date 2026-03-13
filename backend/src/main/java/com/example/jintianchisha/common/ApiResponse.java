package com.example.jintianchisha.common;

/**
 * 全局统一响应对象。
 *
 * <p>前端约定通过 code 判断成功与否，message 作为提示文案，
 * data 存放真正业务数据。</p>
 */
public record ApiResponse<T>(int code, String message, T data) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "success", data);
    }

    public static ApiResponse<Void> success() {
        return new ApiResponse<>(200, "success", null);
    }

    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
