package com.example.jintianchisha.cache;

import com.example.jintianchisha.config.AppCacheProperties;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
/**
 * 基于 ConcurrentHashMap 的本地缓存实现。
 *
 * <p>因为项目当前没有引入 Redis，所以这里承担轻量缓存职责：
 * 对相同请求条件的推荐结果做短时间复用，减少重复调用模型。</p>
 */
public class LocalAppCacheService implements AppCacheService {

    private final AppCacheProperties cacheProperties;
    private final Map<String, TimedEntry<RecommendCacheValue>> recommendCache = new ConcurrentHashMap<>();

    public LocalAppCacheService(AppCacheProperties cacheProperties) {
        this.cacheProperties = cacheProperties;
    }

    @Override
    public RecommendCacheValue getRecommend(String cacheKey) {
        TimedEntry<RecommendCacheValue> entry = recommendCache.get(cacheKey);
        // 读取时顺手清理过期数据，避免无效条目一直留在内存里。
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

    /**
     * 简单的“值 + 过期时间”封装，用来控制缓存失效。
     */
    private record TimedEntry<T>(T value, LocalDateTime expireAt) {
    }
}
