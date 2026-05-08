package com.fu.fuaiagent.rag.factory;


import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

public class LoveAppContextualQueryAugmenterFactory {

    public static ContextualQueryAugmenter newInstance(){
        PromptTemplate promptTemplate = new PromptTemplate("""
                你应该输出一下内容:
                我只能回答关于恋爱的问题，别的问题无法帮到您哦。
                """);
       return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false) // 不允许空上下文
                .emptyContextPromptTemplate(promptTemplate) // 空上下文提示
                .build();
    }
}
