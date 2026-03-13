package com.example.jintianchisha.ai;

import com.example.jintianchisha.dto.DietRecommendRequest;
import com.example.jintianchisha.exception.BizException;
import com.example.jintianchisha.vo.AiStatusVO;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.StringUtils;

@Service
/**
 * 基于 Spring AI 的真实模型实现。
 *
 * <p>当前项目走 OpenAI 兼容接口，因此既可以直连 OpenAI，
 * 也可以通过兼容网关接入其他供应商。</p>
 */
public class SpringAiDietService implements AiDietService {

    private static final Logger log = LoggerFactory.getLogger(SpringAiDietService.class);

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final Double temperature;
    private final ObservationRegistry observationRegistry;
    private volatile ChatClient chatClient;

    public SpringAiDietService(@Value("${spring.ai.openai.api-key:}") String apiKey,
                               @Value("${spring.ai.openai.base-url:https://api.openai.com}") String baseUrl,
                               @Value("${spring.ai.openai.chat.options.model:gpt-4o-mini}") String model,
                               @Value("${spring.ai.openai.chat.options.temperature:0.7}") Double temperature,
                               ObservationRegistry observationRegistry) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.temperature = temperature;
        this.observationRegistry = observationRegistry;
    }

    @Override
    public String generateRecommendation(DietRecommendRequest request, String promptContent) {
        // 不在应用启动阶段强依赖 API Key，而是在真正发起推荐时再给出业务提示，
        // 这样本地开发和前端联调时后端也能正常启动。
        if (!StringUtils.hasText(apiKey)) {
            throw new BizException("AI 模型尚未配置 OPENAI_API_KEY，后端已启动，但当前无法生成推荐。");
        }
        try {
            String content = getChatClient().prompt()
                    .user(promptContent)
                    .call()
                    .content();
            if (content == null || content.isBlank()) {
                throw new BizException("AI 模型未返回有效内容");
            }
            return content.trim();
        } catch (Exception exception) {
            log.error("Spring AI recommendation request failed", exception);
            throw new BizException("AI 模型调用失败，请检查模型配置或稍后重试");
        }
    }

    @Override
    public AiStatusVO status() {
        // 前端通过这个状态决定是否禁用推荐按钮，以及展示什么提示文案。
        if (StringUtils.hasText(apiKey)) {
            return new AiStatusVO(true, "AI 模型已配置，可以正常生成推荐。", model);
        }
        return new AiStatusVO(false, "AI 模型尚未配置 OPENAI_API_KEY，后端可以正常启动，但推荐和重生成功能暂不可用。", model);
    }

    private ChatClient getChatClient() {
        ChatClient localClient = chatClient;
        if (localClient != null) {
            return localClient;
        }
        synchronized (this) {
            // ChatClient 初始化成本较高，只在第一次真正调用模型时延迟创建。
            if (chatClient == null) {
                chatClient = buildChatClient();
            }
            return chatClient;
        }
    }

    private ChatClient buildChatClient() {
        // baseUrl 可切换到任意 OpenAI 兼容网关，因此这里不把供应商写死。
        OpenAiApi.Builder apiBuilder = OpenAiApi.builder().apiKey(apiKey);
        if (StringUtils.hasText(baseUrl)) {
            apiBuilder.baseUrl(baseUrl);
        }

        ToolCallingManager toolCallingManager = DefaultToolCallingManager.builder()
                .observationRegistry(observationRegistry)
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .build();

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(apiBuilder.build())
                .defaultOptions(options)
                .toolCallingManager(toolCallingManager)
                .retryTemplate(RetryTemplate.defaultInstance())
                .observationRegistry(observationRegistry)
                .build();

        return ChatClient.builder(chatModel).build();
    }
}
