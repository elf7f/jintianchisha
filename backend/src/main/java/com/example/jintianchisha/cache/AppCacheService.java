package com.example.jintianchisha.cache;

/**
 * 本地缓存抽象。
 *
 * <p>当前项目只缓存推荐结果，接口仍然单独抽象出来，
 * 便于后续扩展缓存实现或缓存种类。</p>
 */
public interface AppCacheService {

    /**
     * 根据缓存键读取推荐结果；未命中或已过期时返回 null。
     */
    RecommendCacheValue getRecommend(String cacheKey);

    /**
     * 写入推荐结果缓存。
     */
    void putRecommend(String cacheKey, RecommendCacheValue value);
}
