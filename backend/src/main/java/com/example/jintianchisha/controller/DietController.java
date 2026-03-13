package com.example.jintianchisha.controller;

import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.dto.DietRecommendRequest;
import com.example.jintianchisha.entity.SysUser;
import com.example.jintianchisha.service.AuthService;
import com.example.jintianchisha.service.DietService;
import com.example.jintianchisha.vo.DietRecommendVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diet")
public class DietController {

    private final AuthService authService;
    private final DietService dietService;

    public DietController(AuthService authService, DietService dietService) {
        this.authService = authService;
        this.dietService = dietService;
    }

    @PostMapping("/recommend")
    public ApiResponse<DietRecommendVO> recommend(HttpServletRequest httpRequest,
                                                  @Valid @RequestBody DietRecommendRequest request) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(dietService.recommend(user.getId(), request));
    }

    @PostMapping("/regenerate/{recordId}")
    public ApiResponse<DietRecommendVO> regenerate(HttpServletRequest httpRequest,
                                                   @PathVariable Long recordId) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(dietService.regenerate(user.getId(), recordId));
    }
}
