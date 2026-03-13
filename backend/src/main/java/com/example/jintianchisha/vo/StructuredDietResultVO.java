package com.example.jintianchisha.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StructuredDietResultVO(
        String recommendation,
        String reason,
        String budgetReference,
        String nutritionAdvice,
        String executionTips,
        List<String> alternatives
) {

    public StructuredDietResultVO {
        alternatives = alternatives == null ? List.of() : alternatives.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(String::trim)
                .toList();
    }
}
