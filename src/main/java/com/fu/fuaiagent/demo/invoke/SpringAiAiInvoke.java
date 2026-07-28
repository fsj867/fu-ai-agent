package com.fu.fuaiagent.demo.invoke;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SpringAiAiInvoke implements CommandLineRunner {
    @Resource
    private ChatModel dashscopeChatModel; // 引入dashscope的模型
    
    private String prompt = "你好"; // 定义提示词
    private String response = null; // 定义响应
    private String model = "dashscope"; // 定义模型
    @Override
    public void run(String... args) throws Exception {
       // AssistantMessage message = dashscopeChatModel.call(new Prompt("你好")).getResult().getOutput();
        // System.out.println(message.getText());

    }
}
