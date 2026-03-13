package com.example.jintianchisha.controller;

import com.example.jintianchisha.ai.AiDietService;
import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.vo.AiStatusVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final AiDietService aiDietService;

    public SystemController(AiDietService aiDietService) {
        this.aiDietService = aiDietService;
    }

    @GetMapping("/ai-status")
    public ApiResponse<AiStatusVO> aiStatus() {
        return ApiResponse.success(aiDietService.status());
    }
}
