package com.example.jintianchisha.ai;

import com.example.jintianchisha.dto.DietRecommendRequest;
import com.example.jintianchisha.vo.AiStatusVO;

/**
 * AI 推荐能力的统一抽象。
 *
 * <p>业务层只依赖这个接口，不直接依赖具体模型供应商，
 * 这样后续切换实现时不会影响推荐主流程。</p>
 */
public interface AiDietService {

    /**
     * 根据当前推荐条件和已经组装好的 Prompt 生成推荐结果。
     */
    String generateRecommendation(DietRecommendRequest request, String promptContent);

    /**
     * 返回当前 AI 服务是否可用，供前端展示友好提示。
     */
    AiStatusVO status();
}
