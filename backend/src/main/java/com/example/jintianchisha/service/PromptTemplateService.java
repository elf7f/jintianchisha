package com.example.jintianchisha.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.jintianchisha.common.PageResponse;
import com.example.jintianchisha.dto.PromptTemplateSaveRequest;
import com.example.jintianchisha.entity.PromptTemplate;
import com.example.jintianchisha.exception.BizException;
import com.example.jintianchisha.mapper.PromptTemplateMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
/**
 * Prompt 模板维护服务。
 */
public class PromptTemplateService {

    private final PromptTemplateMapper promptTemplateMapper;

    public PromptTemplateService(PromptTemplateMapper promptTemplateMapper) {
        this.promptTemplateMapper = promptTemplateMapper;
    }

    /**
     * 分页查询模板，当前默认按最近更新时间倒序排列。
     */
    public PageResponse<PromptTemplate> page(long current, long size) {
        Page<PromptTemplate> page = promptTemplateMapper.selectPage(
                new Page<>(current, size),
                new LambdaQueryWrapper<PromptTemplate>().orderByDesc(PromptTemplate::getUpdateTime)
        );
        return new PageResponse<>(page.getTotal(), page.getRecords());
    }

    @Transactional
    /**
     * id 有值时走修改；否则走新增。
     */
    public PromptTemplate save(PromptTemplateSaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        if (request.id() != null) {
            PromptTemplate existing = promptTemplateMapper.selectById(request.id());
            if (existing == null) {
                throw new BizException("Prompt 模板不存在");
            }
            existing.setTemplateName(request.templateName());
            existing.setTemplateType(request.templateType());
            existing.setTemplateContent(request.templateContent());
            existing.setStatus(request.status());
            existing.setUpdateTime(now);
            promptTemplateMapper.updateById(existing);
            return existing;
        }

        PromptTemplate created = new PromptTemplate();
        created.setTemplateName(request.templateName());
        created.setTemplateType(request.templateType());
        created.setTemplateContent(request.templateContent());
        created.setStatus(request.status());
        created.setCreateTime(now);
        created.setUpdateTime(now);
        promptTemplateMapper.insert(created);
        return created;
    }
}
