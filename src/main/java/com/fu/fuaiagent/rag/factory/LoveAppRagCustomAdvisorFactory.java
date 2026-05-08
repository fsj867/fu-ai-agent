package com.fu.fuaiagent.rag.factory;

import com.fu.fuaiagent.rag.factory.LoveAppContextualQueryAugmenterFactory;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

/**
 * 自定义RAG检索增强工厂
 */
public class LoveAppRagCustomAdvisorFactory {

    public static RetrievalAugmentationAdvisor createAdvisor(VectorStore vectorStore, String metadata){
        Filter.Expression expression = new FilterExpressionBuilder().ne("filename", metadata).build();// 创建一个过滤条件
        VectorStoreDocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(3)
                .filterExpression(expression)
                .build();
        ContextualQueryAugmenter contextualQueryAugmenter = LoveAppContextualQueryAugmenterFactory.newInstance();
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(documentRetriever) // 设置文档检索器
                .queryAugmenter(contextualQueryAugmenter) // 设置查询增强器
                .build();
    }
}
