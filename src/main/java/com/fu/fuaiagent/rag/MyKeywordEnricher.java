package com.fu.fuaiagent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.stereotype.Component;

import java.util.List;
// 自定义关键词提取
@Component
public class MyKeywordEnricher {

    List<Document> enrichDocuments(List<Document> documents) {
        documents.forEach(this::enrich);
        return documents;
    }
    public void enrich(Document document) {
        String filename = (String)document.getMetadata().get("filename");
        if(filename ==  null){
            return;
        }
        String tag = filename.substring(
                filename.indexOf("+-+") + 3,
                filename.indexOf("篇.md")
        );
        document.getMetadata().put("tag",tag);
    }
}
