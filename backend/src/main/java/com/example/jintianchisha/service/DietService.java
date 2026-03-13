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
/**
 * 饮食推荐核心业务服务。
 *
 * <p>负责把“本次条件”变成一条完整的推荐链路：
 * 选模板 -> 查缓存/调模型 -> 结构化结果 -> 写历史记录。</p>
 */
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
    /**
     * 生成一条新的推荐，并把本次输入和输出都落到历史记录表。
     */
    public DietRecommendVO recommend(Long userId, DietRecommendRequest request) {
        PromptTemplate template = selectTemplate(request);
        GeneratedRecommendation generated = loadOrGenerateRecommendation(request, template);
        DietRecommendRecord record = saveRecord(userId, request, generated);
        return new DietRecommendVO(record.getId(), generated.aiResult(), generated.structuredResult(), templateName(template));
    }

    /**
     * 读取旧记录中的条件，再复用 recommend 主流程。
     */
    public DietRecommendVO regenerate(Long userId, Long recordId) {
        return recommend(userId, toRequest(requireOwnedRecord(userId, recordId)));
    }

    /**
     * 按业务规则自动选择模板类型。
     */
    private PromptTemplate selectTemplate(DietRecommendRequest request) {
        PromptTemplate selected = findLatestEnabledTemplate(resolveTemplateType(request));
        return selected != null ? selected : findLatestEnabledTemplate("GENERAL");
    }

    /**
     * 先按“条件 + 模板”查缓存，未命中时才真正调用模型。
     */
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

    /**
     * 把本次推荐请求和最终结果持久化，供历史记录和收藏模块复用。
     */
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

    /**
     * 校验记录是否属于当前用户，防止越权访问他人历史记录。
     */
    private DietRecommendRecord requireOwnedRecord(Long userId, Long recordId) {
        DietRecommendRecord existing = dietRecommendRecordMapper.selectById(recordId);
        if (existing == null || !Objects.equals(existing.getUserId(), userId)) {
            throw new BizException("推荐记录不存在");
        }
        return existing;
    }

    /**
     * 把历史记录还原成推荐请求对象，供“重新生成”复用。
     */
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

    /**
     * 模板选择规则：
     * 1. 减脂/高蛋白优先；
     * 2. 三人及以上走聚餐模板；
     * 3. 有食材且不是外卖时走家常做饭模板；
     * 4. 其他情况走通用模板。
     */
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

    /**
     * 只从启用状态的模板中挑选最新一条。
     */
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

    /**
     * 用请求条件和模板版本拼接缓存键，确保模板内容变更后旧缓存自动失效。
     */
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

    /**
     * 内部传递用的小对象，把一次模型调用或缓存命中返回的数据收拢到一起。
     */
    private record GeneratedRecommendation(
            String promptContent,
            String aiResult,
            StructuredDietResultVO structuredResult
    ) {
    }
}
