package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 回复角色：assistant / system */
    private String role;

    /** 回复内容 */
    private String content;

    /** 事件类型：text / dish_card / order_card / cart_summary / tool_call / done */
    private String eventType;

    /** 附加数据（JSON 格式，前端按 eventType 解析） */
    private Object payload;
}
