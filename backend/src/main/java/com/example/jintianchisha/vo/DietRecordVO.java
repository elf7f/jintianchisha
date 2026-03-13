package com.example.jintianchisha.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DietRecordVO(
        Long id,
        String mealType,
        Integer peopleCount,
        BigDecimal budgetAmount,
        String tastePreference,
        String tabooInfo,
        String ingredientInfo,
        String diningMode,
        String healthGoal,
        String aiResult,
        StructuredDietResultVO structuredResult,
        LocalDateTime createTime,
        boolean favorite
) {
}
