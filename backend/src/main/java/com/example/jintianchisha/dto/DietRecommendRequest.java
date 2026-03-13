package com.example.jintianchisha.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 发起饮食推荐时的请求参数。
 *
 * <p>这里既承载前端表单字段，也承担基础参数校验职责。</p>
 */
public record DietRecommendRequest(
        @NotBlank(message = "用餐类型不能为空")
        String mealType,
        @NotNull(message = "用餐人数不能为空")
        @Min(value = 1, message = "用餐人数必须大于 0")
        Integer peopleCount,
        @NotNull(message = "预算不能为空")
        @DecimalMin(value = "0.01", message = "预算必须大于 0")
        BigDecimal budgetAmount,
        @Size(max = 255, message = "口味偏好长度不能超过 255")
        String tastePreference,
        @Size(max = 255, message = "忌口信息长度不能超过 255")
        String tabooInfo,
        @Size(max = 255, message = "当前食材长度不能超过 255")
        String ingredientInfo,
        @Size(max = 20, message = "用餐方式长度不能超过 20")
        String diningMode,
        @Size(max = 100, message = "饮食目标长度不能超过 100")
        String healthGoal
) {
}
