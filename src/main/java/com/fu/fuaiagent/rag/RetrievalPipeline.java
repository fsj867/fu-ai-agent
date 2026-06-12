package com.fu.fuaiagent.rag;

import com.fu.fuaiagent.model.dto.RecallResult;
import com.fu.fuaiagent.rag.service.FusionService;
import com.fu.fuaiagent.rag.retriever.KeywordRecallService;
import com.fu.fuaiagent.rag.retriever.VectorRecallService;
import com.fu.fuaiagent.rag.service.QueryRewriteService;
import com.fu.fuaiagent.rag.service.RerankService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

//
@Component
@RequiredArgsConstructor
public class RetrievalPipeline {
    private final KeywordRecallService keywordRecallService;
    private final VectorRecallService vectorRecallService;
    private final FusionService fusionService;
    private final RerankService rerankService;
    private final QueryRewriteService queryRewriteService;
    private static final int TOP_K = 5;
    public List<RecallResult> recall(String query) {
        query = queryRewriteService.rewrite(query); // 重写query
        List<RecallResult> keywordResults = keywordRecallService.recall(query); // ES关键词检索
        List<RecallResult> vectorResults = vectorRecallService.recall(query); // 向量检索
        List<RecallResult> fusionResults = fusionService.fusion(keywordResults, vectorResults); // 融合
        List<RecallResult> rerankResults = rerankService.rerank(fusionResults, query); // 重排
        rerankResults.forEach(r -> {
            double finalScore =
                    (r.getScore() == null ? 0 : r.getScore()) * 0.3
                            + (r.getRerankScore() == null ? 0 : r.getRerankScore()) * 0.7;

            r.setFinalScore(finalScore);
        });

        return rerankResults.stream()
                .sorted((a,b) -> Double.compare(b.getFinalScore(),a.getFinalScore()))
                .limit(TOP_K)
                .toList();
    }
}
