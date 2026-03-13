package com.example.jintianchisha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("prompt_template")
/**
 * Prompt 模板表实体。
 */
public class PromptTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String templateName;
    private String templateType;
    private String templateContent;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
