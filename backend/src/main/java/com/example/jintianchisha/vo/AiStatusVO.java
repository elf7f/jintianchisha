package com.example.jintianchisha.vo;

/**
 * AI 可用状态的返回对象。
 */
public record AiStatusVO(
        boolean configured,
        String message,
        String model
) {
}
