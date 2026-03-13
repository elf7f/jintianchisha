package com.example.jintianchisha.controller;

import com.example.jintianchisha.ai.AiDietService;
import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.vo.AiStatusVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
/**
 * 系统级辅助接口。
 */
public class SystemController {

    private final AiDietService aiDietService;

    public SystemController(AiDietService aiDietService) {
        this.aiDietService = aiDietService;
    }

    @GetMapping("/ai-status")
    /**
     * 返回模型是否可用，前端据此控制按钮状态和提示文案。
     */
    public ApiResponse<AiStatusVO> aiStatus() {
        return ApiResponse.success(aiDietService.status());
    }
}
