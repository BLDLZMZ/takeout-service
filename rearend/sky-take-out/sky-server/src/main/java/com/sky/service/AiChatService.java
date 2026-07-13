package com.sky.service;

import com.sky.dto.AiChatRequestDTO;
import reactor.core.publisher.Flux;

public interface AiChatService {

    /**
     * 处理用户消息，返回流式 AI 回复
     * @param userId 当前用户ID
     * @param request 用户消息
     * @return SSE 流式响应
     */
    Flux<String> chat(Long userId, AiChatRequestDTO request);

    /**
     * 清空用户对话历史
     * @param userId 用户ID
     */
    void clearHistory(Long userId);
}
