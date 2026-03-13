package com.example.jintianchisha.vo;

/**
 * 当前登录用户信息。
 */
public record UserInfoVO(
        Long id,
        String username,
        String nickname,
        Integer status
) {
}
