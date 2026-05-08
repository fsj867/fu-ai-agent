package com.fu.fuaiagent.service;

import com.fu.fuaiagent.model.dto.ChatMemoryMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisMemoryService {

    private final RedisTemplate<String,Object> redisTemplate;
    private static final Integer MAX_MEMORY_SIZE = 20;

    public void save(String sessionId, ChatMemoryMessage message){

        String key = "chat:session:" + sessionId;

        redisTemplate.opsForList().rightPush(key,message); // 保存到列表的右侧

        redisTemplate.opsForList().trim(key, -MAX_MEMORY_SIZE, -1); // 限制存储的记录数20条

        redisTemplate.expire(key, 60*60*24, TimeUnit.SECONDS); // 设置过期时间1天
    }
    public List<Object> getMessages(String sessionId){
        String key = "chat:session:" + sessionId;
        return redisTemplate.opsForList().range(key, 0, -1);
    }
    public void clear(String sessionId){
        String key = "chat:session:" + sessionId;
        redisTemplate.delete(key);
    }
}
