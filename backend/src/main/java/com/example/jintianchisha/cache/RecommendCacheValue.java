package com.example.jintianchisha.cache;

/**
 * 推荐缓存的实际内容。
 *
 * <p>同时缓存 Prompt 和 AI 结果，方便命中缓存时依旧保留调试信息。</p>
 */
public record RecommendCacheValue(
        String promptContent,
        String aiResult
) {
}
