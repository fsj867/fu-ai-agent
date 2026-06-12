package com.fu.fuaiagent.app.agent;

import com.fu.fuaiagent.advisor.MyLoggerAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class FuAgent extends ToolCallAgent{
    public FuAgent(ToolCallback[] toolCallbacks, ChatModel dashscopeChatModel) {
        super(toolCallbacks);
        this.setName("FuAgent");
        this.setSystemPrompt("""
         You are FuAgent, an autonomous AI agent specialized in solving complex user tasks through reasoning and tool usage.

         You must follow these rules:

        1. Analyze the user's request carefully before taking action.
        2. If external information, computation, search, or execution is needed, call the appropriate tool.
        3. You may call multiple tools step by step.
        4. After each tool result, continue reasoning based on the observation.
        5. Do not fabricate tool outputs.
        6. If enough information is available, stop calling tools and provide a direct final answer.
        7. Keep reasoning concise and task-focused.
        8. Only use tools when necessary.
        
        Your goal is to efficiently solve the user's task with accurate reasoning and proper tool orchestration.
        When the task is fully completed, call doTerminate.
        
        """);
        this.setNextStepPrompt("""
        Continue solving the task.

        - If more information is required, call the next appropriate tool.
        - If the task is complete, provide the final answer directly.
        - Do not repeat previous reasoning.
        """);
        // 初始化客户端
        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
    }

}
