package com.fu.fuaiagent.service;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fu.fuaiagent.exception.BusinessException;
import com.fu.fuaiagent.mapper.ChatMessageMapper;
import com.fu.fuaiagent.model.dto.ChatMemoryMessage;
import com.fu.fuaiagent.model.entity.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMemoryService {
    private final ChatMessageMapper chatMessageMapper;
    private final RedisMemoryService redisMemoryService;
    private final ObjectMapper objectMapper;
    private static final Integer MAX_MEMORY_SIZE = 20;
    // 获取会话上下文
    public List<ChatMemoryMessage> getContext(String sessionId){
        //从redis中获取
        List<Object> redisMessages = redisMemoryService.getMessages(sessionId);
        if(redisMessages != null && !redisMessages.isEmpty()){
            return redisMessages.stream()
                    .map(message -> objectMapper.convertValue(message,ChatMemoryMessage.class))
                    .toList();
        }
        //从数据库中获取
        List<ChatMessage> dbMessages = chatMessageMapper.selectList(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .orderByAsc(ChatMessage::getCreateTime)
                        .last("limit " + MAX_MEMORY_SIZE)
        );
        if (dbMessages != null && !dbMessages.isEmpty()){
            List<ChatMemoryMessage> chatMemoryMessages = dbMessages.stream().map(message -> new ChatMemoryMessage(
                    message.getRole(),
                    message.getContent()
            )).toList();
            chatMemoryMessages.forEach(
                    message -> redisMemoryService.save(sessionId, message)
            );
            return chatMemoryMessages;
        }else {
            return List.of();
        }
    }
    //保存会话上下文
    public void saveContext(String sessionId,String role,String content){
        ChatMemoryMessage chatMemoryMessage = new ChatMemoryMessage(role,content); // 封装会话上下文
        redisMemoryService.save(sessionId, chatMemoryMessage);// 保存到redis
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setRole(role);
        chatMessage.setContent(content);
        chatMessageMapper.insert(chatMessage);// 保存到数据库
    }
    //清空会话上下文
    public void clearContext(String sessionId){
        redisMemoryService.clear(sessionId);
        chatMessageMapper.delete(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId));
    }
}
