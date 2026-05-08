package com.fu.fuaiagent.controller;

import com.fu.fuaiagent.model.dto.ChatMemoryMessage;
import com.fu.fuaiagent.service.ChatMemoryService;
import com.fu.fuaiagent.service.RedisMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class HealthController {

    private final ChatMemoryService chatMemoryService;
    private final RedisMemoryService redisMemoryService;
    @GetMapping("/health")
    public List<ChatMemoryMessage> health() {
        chatMemoryService.saveContext("test001","user","hello");
        return chatMemoryService.getContext("test001");

    }
    @GetMapping("/health2")
    public Object health2() {
        redisMemoryService.save("test001",new ChatMemoryMessage(
                "user",
                "hello"
        ));
        return redisMemoryService.getMessages("test001");
    }
}
