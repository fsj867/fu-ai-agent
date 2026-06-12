package com.fu.fuaiagent.app.agent;


import cn.hutool.core.util.StrUtil;
import com.fu.fuaiagent.app.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Data
@Slf4j
public abstract class BaseAgent {
    // 核心属性
    private String name;
    //提示
    private String systemPrompt;
    private String nextStepPrompt;

    //状态
    private AgentState state = AgentState.IDLE;

    //执行控制
    private int maxStep = 10;
    private int currentStep = 0;
    // 最终答案
    private String finalAnswer;
    // 思考
    private String currentThought;
    //llm
    private ChatClient chatClient;

    //上下文
    private List<Message> messageList = new ArrayList<>();
    /*
     * 运行代理
     * @param userPrompt 用户输入
     * @return 执行结果
     */
    public String run(String userPrompt){
        if(state != AgentState.IDLE){
            throw new RuntimeException("Agent is not idle");
        }
        if(StrUtil.isBlank(userPrompt)){
            throw new RuntimeException("User prompt is blank");
        }
        state = AgentState.RUNNING; // 设置状态为运行中
        messageList.add(new UserMessage(userPrompt));
        List<String> result = new ArrayList<>();
        try {
            for (int i = 0; i < maxStep && state != AgentState.FINISHED; i++) {
                int step = i + 1;
                log.info("Agent is running, step: {}", step);
                currentStep = step;
                // 单步执行
                String stepResult = step();
                String resultStr = "step" + step + ": " + stepResult;
                result.add(resultStr);

            }
            // 检测是否超出最大步骤
            if (currentStep >= maxStep && state != AgentState.FINISHED) {
                state = AgentState.ERROR;
                log.info("Agent is finished, step: {}", currentStep);
                result.add("Reach max steps ("+maxStep+"), agent is finished");
            }
            return StrUtil.join("\n", result);
        }catch (Exception e){
                state = AgentState.ERROR;
                log.error("Agent is error, step: {}", currentStep);
                return "Error: " + e.getMessage();
        }finally {
            // 清理资源
            clean();
        }
    }
    /**
     * 运行代理（流式输出）
     * @param userPrompt 用户输入
     * @return SseEmitter实例
     */
    public SseEmitter runStream(String userPrompt){
        SseEmitter sseEmitter = new SseEmitter(300000l);
        // 异步
        CompletableFuture.runAsync(() -> {
            try {
                if(state != AgentState.IDLE){
                    sseEmitter.send("Agent is not idle");
                    sseEmitter.complete();
                    return;
                }
                if(StrUtil.isBlank(userPrompt)){
                    sseEmitter.send("User prompt is blank");
                    sseEmitter.complete();
                    return;
                }
                state = AgentState.RUNNING; // 设置状态为运行中
                messageList.add(new UserMessage(userPrompt));

                try {
                    for (int i = 0; i < maxStep && state == AgentState.RUNNING; i++) {
                        int step = i + 1;
                        log.info("Agent is running, step: {}", step);
                        currentStep = step;
                        // 单步执行
                        String stepResult = step();
                        if(state == AgentState.ERROR){
                            sseEmitter.send(
                                    SseEmitter.event()
                                            .name("error")
                                            .data(stepResult)
                            );
                            break;
                        }
                        if (state == AgentState.FINISHED) {

                                sseEmitter.send(
                                        SseEmitter.event()
                                                .name("final")
                                                .data(getFinalAnswer())
                                );
                            break;
                        }
                        sseEmitter.send(
                                SseEmitter.event()
                                        .name("thinking")
                                        .data(getCurrentThought()));
                    }
                    if (currentStep >= maxStep && state != AgentState.FINISHED) {
                        state = AgentState.ERROR;
                        sseEmitter.send("Reach max steps ("+maxStep+"), agent is finished");

                    }
                    //正常结束
                    sseEmitter.complete();
                }catch(Exception e){
                    state = AgentState.ERROR;
                    try {
                        sseEmitter.send("Error: " + e.getMessage());
                        sseEmitter.complete();
                    }catch (IOException ex){
                        sseEmitter.completeWithError(ex);
                    }
                }finally {
                    // 清理资源
                    clean();
                }
            } catch (IOException e) {
                sseEmitter.completeWithError(e);
            }
            });
        //超时处理
        sseEmitter.onTimeout(()->{
            state = AgentState.ERROR;
            clean();
            log.warn("sse is timeout, agent is error, step: {}", currentStep);
        });
        //完成回调
        sseEmitter.onCompletion(()->{
            if (state == AgentState.RUNNING) {
                state = AgentState.FINISHED;
                log.info("sse is complete, agent is finished, step: {}", currentStep);
            }
            clean();
            log.info("sse if completed");
        });
        return sseEmitter;
    }
    /**
     * 单步执行
     * @return 执行结果
     */
    public abstract String step();
    /**
     * 清理资源
     */
    protected void clean(){
        // 清理资源
        state = AgentState.IDLE;
    }
}
