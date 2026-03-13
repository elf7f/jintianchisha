package com.example.jintianchisha.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cache")
/**
 * 本地缓存相关配置。
 */
public class AppCacheProperties {

    private long recommendTtlMinutes = 15;

    public long getRecommendTtlMinutes() {
        return recommendTtlMinutes;
    }

    public void setRecommendTtlMinutes(long recommendTtlMinutes) {
        this.recommendTtlMinutes = recommendTtlMinutes;
    }
}
