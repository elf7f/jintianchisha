package com.example.jintianchisha.ai;

import com.example.jintianchisha.dto.DietRecommendRequest;
import com.example.jintianchisha.entity.PromptTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
/**
 * 负责把前端输入条件和 Prompt 模板拼成最终发给模型的提示词。
 *
 * <p>这里尽量把 Prompt 结构固定下来，便于后续维护和调试：
 * 角色说明 -> 场景模板 -> 本次条件 -> 输出约束 -> 补充约束。</p>
 */
public class PromptBuilderService {

    private static final String ROLE_DESCRIPTION = """
            你是一名擅长日常饮食搭配的生活饮食助手，需要输出可执行、预算友好、适合真实生活场景的建议。
            """;

    private static final String OUTPUT_REQUIREMENTS = """
            输出格式要求：只能返回 JSON，不要返回 markdown 代码块，不要添加额外说明。
            JSON 结构如下：
            {
              "recommendation": "推荐方案，描述主方案或套餐",
              "reason": "推荐理由，解释为什么适合当前场景",
              "budgetReference": "预算参考，说明总预算或人均预算",
              "nutritionAdvice": "营养建议，说明荤素或蛋白质搭配",
              "executionTips": "执行建议，给出点单或简单做法",
              "alternatives": ["替代方案1", "替代方案2"]
            }
            要求：所有字段必须返回；alternatives 至少给 2 个字符串元素。
            """;

    /**
     * 生成最终 Prompt。业务层只关心“给模型发什么”，不关心拼装细节。
     */
    public String buildPrompt(DietRecommendRequest request, PromptTemplate template) {
        return ROLE_DESCRIPTION
                + buildTemplateSection(template)
                + buildConditions(request)
                + OUTPUT_REQUIREMENTS
                + buildConstraintSection(template);
    }

    /**
     * 展示当前采用的模板名称和类型，便于模型理解这是哪个场景的推荐。
     */
    private String buildTemplateSection(PromptTemplate template) {
        if (template == null) {
            return "";
        }
        return "场景模板：%s（%s）%n".formatted(template.getTemplateName(), template.getTemplateType());
    }

    /**
     * 把本次请求条件展开成固定结构，减少模型对输入顺序的敏感性。
     */
    private String buildConditions(DietRecommendRequest request) {
        return """
                本次推荐条件：
                - 用餐类型：%s
                - 用餐人数：%s
                - 预算：%s
                - 本次口味偏好：%s
                - 本次忌口信息：%s
                - 当前食材：%s
                - 用餐方式：%s
                - 饮食目标：%s
                """.formatted(
                displayText(request.mealType()),
                request.peopleCount() == null ? "无" : request.peopleCount(),
                budgetText(request),
                displayText(request.tastePreference()),
                displayText(request.tabooInfo()),
                displayText(request.ingredientInfo()),
                displayText(request.diningMode()),
                displayText(request.healthGoal())
        );
    }

    /**
     * 模板里维护的文本被视为附加策略，例如“预算优先”“步骤控制在 20 分钟内”。
     */
    private String buildConstraintSection(PromptTemplate template) {
        if (template == null || !StringUtils.hasText(template.getTemplateContent())) {
            return "";
        }
        return "补充约束：%s%n".formatted(template.getTemplateContent());
    }

    private String budgetText(DietRecommendRequest request) {
        if (request.budgetAmount() == null) {
            return "无";
        }
        return request.budgetAmount().stripTrailingZeros().toPlainString() + " 元";
    }

    private String displayText(String value) {
        return StringUtils.hasText(value) ? value : "无";
    }
}
