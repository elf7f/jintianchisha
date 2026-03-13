package com.example.jintianchisha.cache;

public interface AppCacheService {

    RecommendCacheValue getRecommend(String cacheKey);

    void putRecommend(String cacheKey, RecommendCacheValue value);
}
