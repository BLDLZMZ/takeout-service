package com.sky.controller.user;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.dto.AiChatRequestDTO;
import com.sky.properties.JwtProperties;
import com.sky.result.Result;
import com.sky.service.AiChatService;
import com.sky.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user/ai")
@Slf4j
@ConditionalOnProperty(name = "spring.ai.openai.api-key", matchIfMissing = false)
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String HISTORY_KEY_PREFIX = "ai:chat:history:";

    /**
     * 开发态登录桥：用户输入 userId，后端生成 JWT 返回给前端
     */
    @PostMapping("/dev-login")
    public Result<Map<String, Object>> devLogin(@RequestBody Map<String, Object> body) {
        Object userIdObj = body.get("userId");
        if (userIdObj == null) {
            return Result.error("userId 不能为空");
        }
        Long userId = Long.valueOf(userIdObj.toString());

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, userId);
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", userId);
        log.info("AI Chat — 为用户 {} 生成开发测试 token", userId);
        return Result.success(result);
    }

    /**
     * AI 对话 — SSE 流式返回
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chat(@RequestBody AiChatRequestDTO request) {
        Long userId = BaseContext.getCurrentId();
        return aiChatService.chat(userId, request)
                .map(chunk -> "data:" + chunk + "\n\n")
                .concatWithValues("data:[DONE]\n\n");
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/history")
    public Result<List<Object>> getHistory() {
        Long userId = BaseContext.getCurrentId();
        String key = HISTORY_KEY_PREFIX + userId;
        List<Object> history = redisTemplate.opsForList().range(key, 0, -1);
        return Result.success(history);
    }

    /**
     * 清空对话历史
     */
    @DeleteMapping("/history")
    public Result<String> clearHistory() {
        Long userId = BaseContext.getCurrentId();
        aiChatService.clearHistory(userId);
        return Result.success("对话历史已清空");
    }
}
