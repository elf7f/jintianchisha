package com.example.jintianchisha.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 新增或修改 Prompt 模板时的请求参数。
 */
public record PromptTemplateSaveRequest(
        Long id,
        @NotBlank(message = "模板名称不能为空")
        @Size(max = 100, message = "模板名称长度不能超过 100")
        String templateName,
        @NotBlank(message = "模板类型不能为空")
        @Size(max = 50, message = "模板类型长度不能超过 50")
        String templateType,
        @NotBlank(message = "模板内容不能为空")
        String templateContent,
        @NotNull(message = "模板状态不能为空")
        Integer status
) {
}
