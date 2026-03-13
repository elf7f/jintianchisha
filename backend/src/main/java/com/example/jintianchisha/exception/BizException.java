package com.example.jintianchisha.exception;

/**
 * 业务异常。
 *
 * <p>用于把“用户名错误”“记录不存在”这类可预期问题转换成统一的 400 响应。</p>
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
