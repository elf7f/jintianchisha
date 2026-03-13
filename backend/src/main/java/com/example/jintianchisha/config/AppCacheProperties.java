package com.example.jintianchisha.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cache")
public class AppCacheProperties {

    private long recommendTtlMinutes = 15;

    public long getRecommendTtlMinutes() {
        return recommendTtlMinutes;
    }

    public void setRecommendTtlMinutes(long recommendTtlMinutes) {
        this.recommendTtlMinutes = recommendTtlMinutes;
    }
}
