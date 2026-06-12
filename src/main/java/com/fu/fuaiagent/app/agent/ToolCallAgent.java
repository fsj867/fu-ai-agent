package com.fu.fuaiagent.app.agent;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.fu.fuaiagent.app.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 工具调用代理
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallAgent extends ReActAgent {

    // 可用的工具
    private final ToolCallback [] toolCallbacks;

    // 工具返回信息
    private ChatResponse toolResponse;

    // 工具调用管理器
    private final ToolCallingManager toolCallingManager;

    // 工具调用参数
    private final ChatOptions chatOptions;

    public ToolCallAgent(ToolCallback[] toolCallbacks){
        super();
        this.toolCallbacks = toolCallbacks;
        this.toolCallingManager = ToolCallingManager.builder().build();
        this.chatOptions = DashScopeChatOptions.builder()
                .withProxyToolCalls(true) // 开启代理工具调用 禁用Spring AI内置工具调用
                .build();
    }
    @Override
    public boolean think() {
        if(getNextStepPrompt() != null && !StrUtil.isBlank(getNextStepPrompt())){
            // 添加下一步提示
            UserMessage userMessage = new UserMessage(getNextStepPrompt());
            getMessageList().add(userMessage);
        }
        List<Message> messageList = getMessageList();
        Prompt prompt = new Prompt(messageList,chatOptions); // 创建提示包括消息列表和参数
        try{
            ChatClient chatClient = getChatClient();
            //获取带工具调用的响应
            ChatResponse chatResponse = chatClient.prompt(prompt)
                    .system(getSystemPrompt())
                    .tools(toolCallbacks)
                    .call()
                    .chatResponse();
            //记录相应,用于act
            this.toolResponse = chatResponse;
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            // 输出提示信息
            String result = assistantMessage.getText();
            setCurrentThought(result);
            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            log.info(getName()+"的思考："+ result);
            log.info(getName()+"选择了"+toolCalls.size() +"个工具来使用" );
            String toolCallInfo = toolCalls.stream()
                    .map(toolCall -> {
                        return String.format("工具名称：%s,工具参数：%s", toolCall.name(), toolCall.arguments());
                    }).collect(Collectors.joining("\n"));
            log.info(getName()+"工具调用信息：\n"+toolCallInfo);
            // 不调用工具时记录助手信息
            if (toolCalls.isEmpty()){
                messageList.add(assistantMessage);
                setState(AgentState.FINISHED);
                setFinalAnswer(assistantMessage.getText());
                return false;
            }else {
                return true; // 调用工具时助手信息在act中记录
            }
        }catch (Exception e){
            log.error("思考时出现错误："+e.getMessage());
            getMessageList().add(new AssistantMessage("思考时出现错误："+e.getMessage()));
            setState(AgentState.ERROR);
            return false;
        }
    }

    @Override
    public String act() {
        // 如果没有工具调用，则返回没有工具调用
        if(!toolResponse.hasToolCalls()){
            return "没有工具调用";
        }
        Prompt prompt = new Prompt(getMessageList(),chatOptions);
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolResponse);
        //记录上下文信息和工具调用结果
        setMessageList(toolExecutionResult.conversationHistory());
        ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
        String results = toolResponseMessage.getResponses().stream()
                .map(toolResponse -> {
                    return String.format("工具 %s 完成了任务,返回结果：%s", toolResponse.name(), toolResponse.responseData());
                }).collect(Collectors.joining("\n"));
        // 判断是否调用了终止工具
        boolean terminateToolCalled = toolResponseMessage.getResponses().stream()
                .anyMatch(response -> "doTerminate".equals(response.name()));
        if(terminateToolCalled){
            setState(AgentState.FINISHED);// 设置状态为完成
        }
        log.info(getName()+"工具调用结果：\n"+results);
        return results;
    }
}
