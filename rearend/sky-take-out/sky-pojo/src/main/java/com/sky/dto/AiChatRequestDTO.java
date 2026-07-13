package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AiChatRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户发送的消息 */
    private String message;
}
