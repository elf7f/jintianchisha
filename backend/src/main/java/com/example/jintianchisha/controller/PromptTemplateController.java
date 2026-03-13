package com.example.jintianchisha.controller;

import com.example.jintianchisha.common.ApiResponse;
import com.example.jintianchisha.common.PageResponse;
import com.example.jintianchisha.dto.PromptTemplateSaveRequest;
import com.example.jintianchisha.entity.PromptTemplate;
import com.example.jintianchisha.service.PromptTemplateService;
import com.example.jintianchisha.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prompt-template")
public class PromptTemplateController {

    private final AuthService authService;
    private final PromptTemplateService promptTemplateService;

    public PromptTemplateController(AuthService authService, PromptTemplateService promptTemplateService) {
        this.authService = authService;
        this.promptTemplateService = promptTemplateService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<PromptTemplate>> promptPage(HttpServletRequest httpRequest,
                                                                @RequestParam(defaultValue = "1") long current,
                                                                @RequestParam(defaultValue = "10") long size) {
        authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(promptTemplateService.page(current, size));
    }

    @PostMapping("/save")
    public ApiResponse<PromptTemplate> savePrompt(HttpServletRequest httpRequest,
                                                  @Valid @RequestBody PromptTemplateSaveRequest request) {
        authService.requireCurrentUser(httpRequest);
        return ApiResponse.success(promptTemplateService.save(request));
    }
}
