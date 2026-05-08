package com.fu.fuaiagent.rag.retriever;

import com.fu.fuaiagent.model.dto.RecallResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VectorRecallService {
    private final VectorStore vectorStore;

    public List<RecallResult> recall(String query){

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query) // 查询
                        .topK(10) // 返回最相似的10个向量
                        .build()
        );

        return documents.stream()
                .map(doc -> {
                    double distance =
                            ((Number) doc.getMetadata()
                                    .get("distance"))
                                    .doubleValue();
                    double score = 1 - distance;
                    return RecallResult.builder()
                            .document(doc)
                            .score(score)
                            .recallType("vector")
                            .build();}
                 ).toList();
    }
}
