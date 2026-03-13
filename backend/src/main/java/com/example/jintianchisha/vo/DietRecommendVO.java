package com.example.jintianchisha.vo;

public record DietRecommendVO(
        Long recordId,
        String recommendContent,
        StructuredDietResultVO structuredResult,
        String templateName
) {
}
