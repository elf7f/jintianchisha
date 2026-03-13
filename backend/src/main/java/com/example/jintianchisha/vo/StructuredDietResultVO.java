package com.example.jintianchisha.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
/**
 * 结构化推荐结果对象。
 *
 * <p>这也是前端推荐卡片的核心数据来源。</p>
 */
public record StructuredDietResultVO(
        String recommendation,
        String reason,
        String budgetReference,
        String nutritionAdvice,
        String executionTips,
        List<String> alternatives
) {

    public StructuredDietResultVO {
        // 统一过滤空替换项，避免前端渲染出空行。
        alternatives = alternatives == null ? List.of() : alternatives.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(String::trim)
                .toList();
    }
}
