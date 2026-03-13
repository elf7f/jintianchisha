package com.example.jintianchisha.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.jintianchisha.cache.AppCacheService;
import com.example.jintianchisha.cache.RecommendCacheValue;
import com.example.jintianchisha.ai.AiDietService;
import com.example.jintianchisha.ai.DietResultCodec;
import com.example.jintianchisha.ai.PromptBuilderService;
import com.example.jintianchisha.dto.DietRecommendRequest;
import com.example.jintianchisha.entity.DietRecommendRecord;
import com.example.jintianchisha.entity.PromptTemplate;
import com.example.jintianchisha.exception.BizException;
import com.example.jintianchisha.mapper.DietRecommendRecordMapper;
import com.example.jintianchisha.mapper.PromptTemplateMapper;
import com.example.jintianchisha.vo.DietRecommendVO;
import com.example.jintianchisha.vo.StructuredDietResultVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class DietService {

    private final AppCacheService appCacheService;
    private final AiDietService aiDietService;
    private final DietResultCodec dietResultCodec;
    private final PromptBuilderService promptBuilderService;
    private final PromptTemplateMapper promptTemplateMapper;
    private final DietRecommendRecordMapper dietRecommendRecordMapper;

    public DietService(AppCacheService appCacheService,
                       AiDietService aiDietService,
                       DietResultCodec dietResultCodec,
                       PromptBuilderService promptBuilderService,
                       PromptTemplateMapper promptTemplateMapper,
                       DietRecommendRecordMapper dietRecommendRecordMapper) {
        this.appCacheService = appCacheService;
        this.aiDietService = aiDietService;
        this.dietResultCodec = dietResultCodec;
        this.promptBuilderService = promptBuilderService;
        this.promptTemplateMapper = promptTemplateMapper;
        this.dietRecommendRecordMapper = dietRecommendRecordMapper;
    }

    @Transactional
    public DietRecommendVO recommend(Long userId, DietRecommendRequest request) {
        PromptTemplate template = selectTemplate(request);
        GeneratedRecommendation generated = loadOrGenerateRecommendation(request, template);
        DietRecommendRecord record = saveRecord(userId, request, generated);
        return new DietRecommendVO(record.getId(), generated.aiResult(), generated.structuredResult(), templateName(template));
    }

    public DietRecommendVO regenerate(Long userId, Long recordId) {
        return recommend(userId, toRequest(requireOwnedRecord(userId, recordId)));
    }

    private PromptTemplate selectTemplate(DietRecommendRequest request) {
        PromptTemplate selected = findLatestEnabledTemplate(resolveTemplateType(request));
        return selected != null ? selected : findLatestEnabledTemplate("GENERAL");
    }

    private GeneratedRecommendation loadOrGenerateRecommendation(DietRecommendRequest request, PromptTemplate template) {
        RecommendCacheValue cachedRecommendation = appCacheService.getRecommend(buildCacheKey(request, template));
        if (cachedRecommendation != null) {
            return new GeneratedRecommendation(
                    cachedRecommendation.promptContent(),
                    cachedRecommendation.aiResult(),
                    dietResultCodec.parse(cachedRecommendation.aiResult())
            );
        }

        String promptContent = promptBuilderService.buildPrompt(request, template);
        StructuredDietResultVO structuredResult = dietResultCodec.parse(
                aiDietService.generateRecommendation(request, promptContent)
        );
        String aiResult = dietResultCodec.toJson(structuredResult);
        appCacheService.putRecommend(buildCacheKey(request, template), new RecommendCacheValue(promptContent, aiResult));
        return new GeneratedRecommendation(promptContent, aiResult, structuredResult);
    }

    private DietRecommendRecord saveRecord(Long userId, DietRecommendRequest request, GeneratedRecommendation generated) {
        DietRecommendRecord record = new DietRecommendRecord();
        record.setUserId(userId);
        record.setMealType(request.mealType());
        record.setPeopleCount(request.peopleCount());
        record.setBudgetAmount(request.budgetAmount());
        record.setTastePreference(request.tastePreference());
        record.setTabooInfo(request.tabooInfo());
        record.setIngredientInfo(request.ingredientInfo());
        record.setDiningMode(request.diningMode());
        record.setHealthGoal(request.healthGoal());
        record.setPromptContent(generated.promptContent());
        record.setAiResult(generated.aiResult());
        record.setCreateTime(LocalDateTime.now());
        dietRecommendRecordMapper.insert(record);
        return record;
    }

    private DietRecommendRecord requireOwnedRecord(Long userId, Long recordId) {
        DietRecommendRecord existing = dietRecommendRecordMapper.selectById(recordId);
        if (existing == null || !Objects.equals(existing.getUserId(), userId)) {
            throw new BizException("推荐记录不存在");
        }
        return existing;
    }

    private DietRecommendRequest toRequest(DietRecommendRecord record) {
        return new DietRecommendRequest(
                record.getMealType(),
                record.getPeopleCount(),
                record.getBudgetAmount() == null ? BigDecimal.ZERO : record.getBudgetAmount(),
                record.getTastePreference(),
                record.getTabooInfo(),
                record.getIngredientInfo(),
                record.getDiningMode(),
                record.getHealthGoal()
        );
    }

    private String resolveTemplateType(DietRecommendRequest request) {
        String goal = safeText(request.healthGoal());
        if (goal.contains("减脂") || goal.contains("高蛋白")) {
            return "SLIM";
        }
        if (request.peopleCount() != null && request.peopleCount() >= 3) {
            return "GROUP";
        }
        if (StringUtils.hasText(request.ingredientInfo()) && !"外卖".equals(request.diningMode())) {
            return "HOME";
        }
        return "GENERAL";
    }

    private PromptTemplate findLatestEnabledTemplate(String templateType) {
        List<PromptTemplate> templates = promptTemplateMapper.selectList(new LambdaQueryWrapper<PromptTemplate>()
                .eq(PromptTemplate::getStatus, 1)
                .eq(PromptTemplate::getTemplateType, templateType)
                .orderByDesc(PromptTemplate::getUpdateTime));
        return templates.isEmpty() ? null : templates.get(0);
    }

    private String templateName(PromptTemplate template) {
        return template == null ? null : template.getTemplateName();
    }

    private String buildCacheKey(DietRecommendRequest request, PromptTemplate template) {
        String rawKey = safeText(request.mealType()) + "|" +
                request.peopleCount() + "|" +
                request.budgetAmount() + "|" +
                safeText(request.tastePreference()) + "|" +
                safeText(request.tabooInfo()) + "|" +
                safeText(request.ingredientInfo()) + "|" +
                safeText(request.diningMode()) + "|" +
                safeText(request.healthGoal()) + "|" +
                (template == null ? "" : template.getId() + ":" + template.getUpdateTime());
        return DigestUtils.md5DigestAsHex(rawKey.getBytes(StandardCharsets.UTF_8));
    }

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }

    private record GeneratedRecommendation(
            String promptContent,
            String aiResult,
            StructuredDietResultVO structuredResult
    ) {
    }
}
