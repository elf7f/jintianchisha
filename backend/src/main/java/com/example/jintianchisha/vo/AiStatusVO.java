package com.example.jintianchisha.vo;

public record AiStatusVO(
        boolean configured,
        String message,
        String model
) {
}
