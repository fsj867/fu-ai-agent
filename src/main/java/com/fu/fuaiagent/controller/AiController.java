package com.fu.fuaiagent.controller;

import com.fu.fuaiagent.app.LoveApp;
import com.fu.fuaiagent.app.agent.BaseAgent;
import com.fu.fuaiagent.app.agent.FuAgent;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class AiController {
    @Resource
    private LoveApp loveApp;
    @Resource
    private ToolCallback[] allTools;
    @Resource
    private ChatModel dashscopeChatModel;
    @Resource
    private FuAgent fuAgent;
    @GetMapping("/dochat/sync")
    public String doChatSync(String message,String chatId) {
        return loveApp.doChat(message,chatId);
    }
    @GetMapping(value = "/dochat/sse",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatSse(String message, String chatId) {
        return loveApp.doChatWithStream(message,chatId);
    }
    @GetMapping("/agent/chat")
    public SseEmitter dochatWithAgent(String message) {
        return fuAgent.runStream(message);
    }

}
