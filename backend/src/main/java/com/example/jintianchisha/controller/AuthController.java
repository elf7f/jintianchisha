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
/**
 * 登录态相关接口。
 *
 * <p>当前项目使用 Session 保存登录状态，因此接口非常简单：
 * 登录时写 Session，后续通过 Session 读取当前用户。</p>
 */
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    /**
     * 登录成功后返回当前用户信息，前端据此更新本地登录态。
     */
    public ApiResponse<UserInfoVO> login(@Valid @RequestBody AuthLoginRequest request,
                                         HttpServletRequest httpRequest) {
        return ApiResponse.success(authService.login(request, httpRequest));
    }

    @GetMapping("/info")
    /**
     * 获取当前 Session 对应的登录用户。
     */
    public ApiResponse<UserInfoVO> info(HttpServletRequest httpRequest) {
        return ApiResponse.success(authService.getCurrentUserInfo(httpRequest));
    }

    @PostMapping("/logout")
    /**
     * 清空 Session，完成退出登录。
     */
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        authService.logout(httpRequest);
        return ApiResponse.success();
    }
}
