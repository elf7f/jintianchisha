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
public class DietResultCodec {

    private static final Pattern CODE_FENCE_PATTERN = Pattern.compile("^```(?:json)?\\s*(.*?)\\s*```$", Pattern.DOTALL);
    private static final Pattern JSON_BODY_PATTERN = Pattern.compile("\\{.*}", Pattern.DOTALL);
    private static final Pattern RECOMMENDATION_PREFIX_PATTERN = Pattern.compile("^(?:主方案|推荐方案)\\s*[:：]\\s*");

    private final ObjectMapper objectMapper;

    public DietResultCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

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

    private String cleanup(String rawResult) {
        String value = rawResult == null ? "" : rawResult.trim();
        Matcher fenceMatcher = CODE_FENCE_PATTERN.matcher(value);
        if (fenceMatcher.matches()) {
            return fenceMatcher.group(1).trim();
        }
        return value;
    }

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

    private String trimRecommendation(String value) {
        String normalized = trimToDefault(value, "暂无推荐方案");
        return RECOMMENDATION_PREFIX_PATTERN.matcher(normalized).replaceFirst("").trim();
    }
}
