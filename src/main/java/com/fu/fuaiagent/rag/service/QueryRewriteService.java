package com.fu.fuaiagent.rag.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class QueryRewriteService {
    private final ChatModel dashscopeChatModel;

    public String rewrite(String query) {

        String str = """
                你是检索查询优化器。
                请把用户问题改写成适合知识库检索的关键词短语。

                要求：
                - 输出3条，用 / 分隔
                - 不要解释
                - 不要标点

                用户问题：%s
                """.formatted(query);
        Prompt prompt = new Prompt(str);
        try {
            String result = dashscopeChatModel.call(prompt).getResult().getOutput().getText();
            return result == null ? query : result.trim();
        }catch (Exception e){
            return query;
        }
    }
}
