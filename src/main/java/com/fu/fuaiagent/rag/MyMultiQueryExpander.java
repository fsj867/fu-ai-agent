package com.fu.fuaiagent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.stereotype.Component;

import java.util.List;
// 自定义多查询扩展
@Component
public class MyMultiQueryExpander {

    @Resource
    private ChatModel dashscopeChatModel;
    public List<Query> expand(Query query){
        MultiQueryExpander multiQueryExpander = MultiQueryExpander.builder()
                .chatClientBuilder(ChatClient.builder(dashscopeChatModel))
                .numberOfQueries(3)
                .includeOriginal(true)
                .build();
        return multiQueryExpander.expand(query);
    }
}
