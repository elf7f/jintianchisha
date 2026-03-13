package com.example.jintianchisha.ai;

import com.example.jintianchisha.exception.BizException;
import com.example.jintianchisha.vo.StructuredDietResultVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
/**
 * 负责把模型原始输出转换成前后端都能稳定消费的结构化结果。
 *
 * <p>理想情况下模型会直接返回 JSON，但实际调用中经常会出现：
 * 1. 包裹了 markdown 代码块；
 * 2. 只返回半结构化文本；
 * 3. 字段不完整。
 * 所以这里要同时承担清洗、解析、兜底和标准化四个职责。</p>
 */
public class DietResultCodec {

    private static final Pattern CODE_FENCE_PATTERN = Pattern.compile("^```(?:json)?\\s*(.*?)\\s*```$", Pattern.DOTALL);
    private static final Pattern JSON_BODY_PATTERN = Pattern.compile("\\{.*}", Pattern.DOTALL);
    private static final Pattern RECOMMENDATION_PREFIX_PATTERN = Pattern.compile("^(?:主方案|推荐方案)\\s*[:：]\\s*");

    private final ObjectMapper objectMapper;

    public DietResultCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 优先按 JSON 解析；如果模型没有严格遵守格式，再退回文本分段解析。
     */
    public StructuredDietResultVO parse(String rawResult) {
        String cleaned = cleanup(rawResult);
        if (!StringUtils.hasText(cleaned)) {
            throw new BizException("AI 模型未返回有效内容");
        }

        StructuredDietResultVO jsonParsed = tryParseJson(cleaned);
        if (jsonParsed != null) {
            return normalize(jsonParsed);
        }

        StructuredDietResultVO textParsed = parseSections(cleaned);
        return normalize(textParsed);
    }

    /**
     * 把结构化对象重新序列化成标准 JSON，统一保存到数据库。
     */
    public String toJson(StructuredDietResultVO result) {
        try {
            return objectMapper.writeValueAsString(normalize(result));
        } catch (JsonProcessingException exception) {
            throw new BizException("结构化结果序列化失败");
        }
    }

    private StructuredDietResultVO tryParseJson(String cleaned) {
        String jsonCandidate = extractJson(cleaned);
        if (!StringUtils.hasText(jsonCandidate)) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(jsonCandidate);
            return new StructuredDietResultVO(
                    readText(node, "recommendation"),
                    readText(node, "reason"),
                    readText(node, "budgetReference"),
                    readText(node, "nutritionAdvice"),
                    readText(node, "executionTips"),
                    readAlternatives(node.get("alternatives"))
            );
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 当模型返回的不是 JSON，而是“推荐方案：... 推荐理由：...”这类文本时，
     * 尝试按中文标题分段提取。
     */
    private StructuredDietResultVO parseSections(String cleaned) {
        return new StructuredDietResultVO(
                findSection(cleaned, "推荐方案", "recommendation"),
                findSection(cleaned, "推荐理由", "reason"),
                findSection(cleaned, "预算参考", "budgetReference"),
                findSection(cleaned, "营养建议", "nutritionAdvice"),
                findSection(cleaned, "执行建议", "executionTips", "简单做法", "点单建议"),
                splitAlternatives(findSection(cleaned, "替换方案", "alternatives"))
        );
    }

    /**
     * 把空字段补成默认文案，避免前端展示时出现大量空白区域。
     */
    private StructuredDietResultVO normalize(StructuredDietResultVO result) {
        if (result == null) {
            return fallback("");
        }
        if (!StringUtils.hasText(result.recommendation())) {
            return fallback(result.reason());
        }
        return new StructuredDietResultVO(
                trimRecommendation(result.recommendation()),
                trimToDefault(result.reason(), "模型未返回标准理由说明，已保留核心推荐内容。"),
                trimToDefault(result.budgetReference(), "预算信息未明确给出，建议按原始预算控制。"),
                trimToDefault(result.nutritionAdvice(), "建议保持蛋白质、蔬菜和主食的基本搭配。"),
                trimToDefault(result.executionTips(), "可根据外卖或自做场景灵活调整执行方式。"),
                result.alternatives()
        );
    }

    /**
     * 最后的兜底结果。哪怕模型完全没按要求返回，也尽量给前端一份可展示的数据。
     */
    private StructuredDietResultVO fallback(String rawContent) {
        String recommendation = trimRecommendation(rawContent);
        return new StructuredDietResultVO(
                recommendation,
                "模型未严格返回 JSON，已自动回退为文本结果。",
                "预算信息请结合本次输入预算自行控制。",
                "建议至少保证一份蛋白质和一份蔬菜。",
                "如果当前方案不方便执行，可按相近预算替换成汤面、盖饭或轻食。",
                List.of("汤面类快手方案", "盖饭或轻食替代方案")
        );
    }

    /**
     * 兼容模型把 JSON 放进 ```json 代码块里的情况。
     */
    private String cleanup(String rawResult) {
        String value = rawResult == null ? "" : rawResult.trim();
        Matcher fenceMatcher = CODE_FENCE_PATTERN.matcher(value);
        if (fenceMatcher.matches()) {
            return fenceMatcher.group(1).trim();
        }
        return value;
    }

    /**
     * 有些模型会在 JSON 前后补解释文字，这里只截取中间的 JSON 主体。
     */
    private String extractJson(String cleaned) {
        if (cleaned.startsWith("{") && cleaned.endsWith("}")) {
            return cleaned;
        }
        Matcher matcher = JSON_BODY_PATTERN.matcher(cleaned);
        return matcher.find() ? matcher.group() : null;
    }

    private String readText(JsonNode node, String field) {
        JsonNode child = node.get(field);
        if (child == null || child.isNull()) {
            return "";
        }
        return child.isTextual() ? child.asText().trim() : child.toString();
    }

    private List<String> readAlternatives(JsonNode node) {
        if (node == null || node.isNull()) {
            return List.of();
        }
        if (node.isArray()) {
            List<String> items = new ArrayList<>();
            node.forEach(item -> {
                String text = item.isTextual() ? item.asText().trim() : item.toString();
                if (StringUtils.hasText(text)) {
                    items.add(text);
                }
            });
            return items;
        }
        if (node.isTextual()) {
            return splitAlternatives(node.asText());
        }
        return List.of();
    }

    /**
     * 从半结构化文本中提取一个标题对应的内容块。
     */
    private String findSection(String content, String... keys) {
        for (String key : keys) {
            Pattern pattern = Pattern.compile("(?is)(?:^|\\n)\\s*" + Pattern.quote(key) + "\\s*[:：]\\s*(.*?)(?=\\n\\s*[\\p{IsHan}A-Za-z]+\\s*[:：]|$)");
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                String section = matcher.group(1).trim();
                if (StringUtils.hasText(section)) {
                    return section;
                }
            }
        }
        return "";
    }

    /**
     * 把“替换方案1；替换方案2”这类文本切成数组，方便前端逐条展示。
     */
    private List<String> splitAlternatives(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }
        return List.of(value.split("[\\n；;]+"))
                .stream()
                .map(item -> item.replaceFirst("^[-*\\d.、\\s]+", "").trim())
                .filter(StringUtils::hasText)
                .toList();
    }

    private String trimToDefault(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    /**
     * 统一去掉“主方案：”“推荐方案：”等前缀，避免前端重复显示标题。
     */
    private String trimRecommendation(String value) {
        String normalized = trimToDefault(value, "暂无推荐方案");
        return RECOMMENDATION_PREFIX_PATTERN.matcher(normalized).replaceFirst("").trim();
    }
}
