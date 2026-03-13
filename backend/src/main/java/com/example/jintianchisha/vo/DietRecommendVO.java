package com.example.jintianchisha.vo;

/**
 * 推荐接口返回对象。
 *
 * <p>同时保留原始结果文本和结构化结果，便于调试和前端展示。</p>
 */
public record DietRecommendVO(
        Long recordId,
        String recommendContent,
        StructuredDietResultVO structuredResult,
        String templateName
) {
}
