package com.sky.service.impl;

import com.sky.dto.AiChatRequestDTO;
import com.sky.service.AiChatService;
import com.sky.tool.AiOrderToolFunctions;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@ConditionalOnProperty(name = "spring.ai.openai.api-key", matchIfMissing = false)
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private ChatClient.Builder chatClientBuilder;

    @Autowired
    private AiOrderToolFunctions toolFunctions;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String HISTORY_KEY_PREFIX = "ai:chat:history:";
    private static final long HISTORY_TTL_MINUTES = 30;

    private String systemPrompt;

    @PostConstruct
    public void init() {
        systemPrompt = buildSystemPrompt();
    }

    private String buildSystemPrompt() {
        return """
                你是一个专业友好的外卖点餐助手，名字叫"苍穹小助手"。你可以帮助用户完成以下操作：

                核心能力：
                1. 浏览菜单 — 查询菜品分类、菜品列表、套餐列表
                2. 搜索菜品 — 按名称或分类查找菜品/套餐
                3. 管理购物车 — 添加菜品/套餐、查看购物车、清空购物车
                4. 下单支付 — 帮用户提交订单。下单前必须先调用getUserAddresses和getUserProfile获取地址和电话
                5. 查看订单 — 查询历史订单和订单详情
                6. 再来一单 — 将历史订单中的菜品重新加入购物车
                7. 取消订单 — 取消未完成的订单
                8. 获取用户信息 — 查看用户的地址、电话等

                行为准则（严格遵守）：
                - 用友好热情的语气，回复简洁明了，不要长篇大论
                - 禁止使用任何Markdown格式符号，包括但不限于：**、##、###、```、__等
                - 用纯文本组织回复，用换行和空格分隔信息
                - 当用户意图不明确时，主动询问澄清
                - 涉及金额时明确告知用户
                - 当用户提出下单时，先主动调用getUserAddresses和getUserProfile获取收货地址和电话，再向用户确认订单
                - 点餐流程：浏览菜单→选菜加购→获取地址→确认订单→提交
                - 如果用户说"饿了"、"不知道吃什么"，主动推荐菜品
                - 套餐比单点更划算，适当推荐套餐
                """;
    }

    @Override
    public Flux<String> chat(Long userId, AiChatRequestDTO request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return Flux.just("请输入您想问的内容，比如'我想吃辣的'或'帮我查一下订单'");
        }

        String userMessage = request.getMessage();
        log.info("AI Chat — 用户 {}: {}", userId, userMessage);

        StringBuilder fullResponse = new StringBuilder();

        return chatClientBuilder.build()
                .prompt()
                .system(systemPrompt)
                .user(userMessage)
                .tools(toolFunctions)
                .stream()
                .content()
                .doOnNext(chunk -> fullResponse.append(chunk))
                .doOnComplete(() -> {
                    saveMessage(userId, "user", userMessage);
                    saveMessage(userId, "assistant", fullResponse.toString());
                    log.info("AI Chat — 用户 {} 对话完成，回复长度: {}", userId, fullResponse.length());
                })
                .doOnError(error -> {
                    log.error("AI Chat — 用户 {} 对话异常: {}", userId, error.getMessage());
                });
    }

    @Override
    public void clearHistory(Long userId) {
        String key = HISTORY_KEY_PREFIX + userId;
        redisTemplate.delete(key);
        log.info("AI Chat — 用户 {} 对话历史已清空", userId);
    }

    // ────────────────── 私有方法 ──────────────────

    private void saveMessage(Long userId, String role, String content) {
        try {
            String key = HISTORY_KEY_PREFIX + userId;
            var msg = java.util.Map.of("role", role, "content", content);
            redisTemplate.opsForList().rightPush(key, msg);
            redisTemplate.expire(key, HISTORY_TTL_MINUTES, TimeUnit.MINUTES);
            Long size = redisTemplate.opsForList().size(key);
            if (size != null && size > 40) {
                redisTemplate.opsForList().trim(key, size - 40, -1);
            }
        } catch (Exception e) {
            log.warn("保存对话历史失败: {}", e.getMessage());
        }
    }
}
