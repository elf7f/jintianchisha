package com.example.jintianchisha.cache;

import com.example.jintianchisha.config.AppCacheProperties;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LocalAppCacheService implements AppCacheService {

    private final AppCacheProperties cacheProperties;
    private final Map<String, TimedEntry<RecommendCacheValue>> recommendCache = new ConcurrentHashMap<>();

    public LocalAppCacheService(AppCacheProperties cacheProperties) {
        this.cacheProperties = cacheProperties;
    }

    @Override
    public RecommendCacheValue getRecommend(String cacheKey) {
        TimedEntry<RecommendCacheValue> entry = recommendCache.get(cacheKey);
        if (entry == null || entry.expireAt().isBefore(LocalDateTime.now())) {
            recommendCache.remove(cacheKey);
            return null;
        }
        return entry.value();
    }

    @Override
    public void putRecommend(String cacheKey, RecommendCacheValue value) {
        recommendCache.put(cacheKey, new TimedEntry<>(
                value,
                LocalDateTime.now().plusMinutes(cacheProperties.getRecommendTtlMinutes())
        ));
    }

    private record TimedEntry<T>(T value, LocalDateTime expireAt) {
    }
}
