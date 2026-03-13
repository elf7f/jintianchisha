package com.example.jintianchisha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("diet_recommend_record")
public class DietRecommendRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String mealType;
    private Integer peopleCount;
    private BigDecimal budgetAmount;
    private String tastePreference;
    private String tabooInfo;
    private String ingredientInfo;
    private String diningMode;
    private String healthGoal;
    private String promptContent;
    private String aiResult;
    private LocalDateTime createTime;
}
