package com.fu.fuaiagent.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
//Redis 存储的会话上下文消息
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMemoryMessage implements Serializable {
    // 角色
    private String role;
    // 内容
    private String content;
}
