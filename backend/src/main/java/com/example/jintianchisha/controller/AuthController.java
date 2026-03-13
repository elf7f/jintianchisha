package com.example.jintianchisha.controller;

import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.dto.AuthLoginRequest;
import com.example.jintianchisha.service.AuthService;
import com.example.jintianchisha.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<UserInfoVO> login(@Valid @RequestBody AuthLoginRequest request,
                                         HttpServletRequest httpRequest) {
        return ApiResponse.success(authService.login(request, httpRequest));
    }

    @GetMapping("/info")
    public ApiResponse<UserInfoVO> info(HttpServletRequest httpRequest) {
        return ApiResponse.success(authService.getCurrentUserInfo(httpRequest));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        authService.logout(httpRequest);
        return ApiResponse.success();
    }
}
