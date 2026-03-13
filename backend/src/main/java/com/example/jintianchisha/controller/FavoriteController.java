package com.example.jintianchisha.controller;

import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.common.PageResponse;
import com.example.jintianchisha.entity.SysUser;
import com.example.jintianchisha.service.AuthService;
import com.example.jintianchisha.service.FavoriteService;
import com.example.jintianchisha.vo.DietRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorite")
/**
 * 收藏相关接口。
 */
public class FavoriteController {

    private final AuthService authService;
    private final FavoriteService favoriteService;

    public FavoriteController(AuthService authService, FavoriteService favoriteService) {
        this.authService = authService;
        this.favoriteService = favoriteService;
    }

    @PostMapping("/add/{recordId}")
    /**
     * 把一条推荐记录加入收藏。
     */
    public ApiResponse<Void> add(HttpServletRequest httpRequest,
                                 @PathVariable Long recordId) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        favoriteService.add(user.getId(), recordId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{recordId}")
    /**
     * 取消收藏。
     */
    public ApiResponse<Void> remove(HttpServletRequest httpRequest,
                                    @PathVariable Long recordId) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        favoriteService.remove(user.getId(), recordId);
        return ApiResponse.success();
    }

    @GetMapping("/page")
    /**
     * 分页查看当前用户的收藏结果。
     */
    public ApiResponse<PageResponse<DietRecordVO>> page(HttpServletRequest httpRequest,
                                                        @RequestParam(defaultValue = "1") long current,
                                                        @RequestParam(defaultValue = "10") long size) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(favoriteService.pageMine(user.getId(), current, size));
    }
}
