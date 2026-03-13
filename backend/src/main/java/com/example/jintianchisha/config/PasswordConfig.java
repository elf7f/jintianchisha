package com.example.jintianchisha.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
/**
 * 密码加密相关配置。
 */
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 登录时通过同一个 PasswordEncoder 做密码比对。
        return new BCryptPasswordEncoder();
    }
}
