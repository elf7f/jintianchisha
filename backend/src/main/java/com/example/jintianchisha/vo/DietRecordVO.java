package com.example.jintianchisha.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 历史记录和收藏列表共用的展示对象。
 */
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
