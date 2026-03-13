package com.example.jintianchisha.controller;

import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.common.PageResponse;
import com.example.jintianchisha.entity.SysUser;
import com.example.jintianchisha.service.AuthService;
import com.example.jintianchisha.service.RecordService;
import com.example.jintianchisha.vo.DietRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/record")
public class RecordController {

    private final AuthService authService;
    private final RecordService recordService;

    public RecordController(AuthService authService, RecordService recordService) {
        this.authService = authService;
        this.recordService = recordService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<DietRecordVO>> page(HttpServletRequest httpRequest,
                                                        @RequestParam(defaultValue = "1") long current,
                                                        @RequestParam(defaultValue = "10") long size) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(recordService.pageMine(user.getId(), current, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<DietRecordVO> detail(HttpServletRequest httpRequest,
                                            @PathVariable Long id) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(recordService.detailMine(user.getId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(HttpServletRequest httpRequest,
                                    @PathVariable Long id) {
        SysUser user = authService.requireCurrentUser(httpRequest);
        recordService.deleteMine(user.getId(), id);
        return ApiResponse.success();
    }
}
