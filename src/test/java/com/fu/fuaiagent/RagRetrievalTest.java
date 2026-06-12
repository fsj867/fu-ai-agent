package com.fu.fuaiagent;


import com.fu.fuaiagent.model.dto.RecallResult;
import com.fu.fuaiagent.rag.retriever.KeywordRecallService;
import com.fu.fuaiagent.rag.retriever.VectorRecallService;
import com.fu.fuaiagent.rag.service.FusionService;
import com.fu.fuaiagent.rag.service.RerankService;
import com.fu.fuaiagent.rag.service.QueryRewriteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest
@ActiveProfiles("local")
public class RagRetrievalTest {

    @Autowired
    private KeywordRecallService keywordRecallService;

    @Autowired
    private VectorRecallService vectorRecallService;

    @Autowired
    private FusionService fusionService;

    @Autowired
    private RerankService rerankService;

    @Autowired
    private QueryRewriteService queryRewriteService;

    private static final String TEST_QUERY = "怎么提高魅力，我是单身";

    /**
     * 测试1：仅使用Elasticsearch关键词检索
     */
    @Test
    public void test1_KeywordOnly() {
        System.out.println("========== 测试1：仅ES关键词检索 ==========");
        System.out.println("查询: " + TEST_QUERY);

        String rewrittenQuery = queryRewriteService.rewrite(TEST_QUERY);
        System.out.println("重写后查询: " + rewrittenQuery);
        System.out.println();

        List<RecallResult> results = keywordRecallService.recall(rewrittenQuery);

        System.out.println("召回数量: " + results.size());
        System.out.println("召回结果:");
        for (int i = 0; i < results.size(); i++) {
            RecallResult result = results.get(i);
            System.out.println((i + 1) + ". [" + result.getRecallType() + "] " +
                    "分数: " + String.format("%.4f", result.getScore()) + " | " +
                    "标题: " + result.getDocument().getMetadata().get("title") + " | " +
                    "标签: " + result.getDocument().getMetadata().get("tag"));
            System.out.println("   内容: " + truncate(result.getDocument().getText(), 100));
        }
        System.out.println();
    }

    /**
     * 测试2：仅使用PgVector向量检索
     */
    @Test
    public void test2_VectorOnly() {
        System.out.println("========== 测试2：仅PgVector向量检索 ==========");
        System.out.println("查询: " + TEST_QUERY);

        String rewrittenQuery = queryRewriteService.rewrite(TEST_QUERY);
        System.out.println("重写后查询: " + rewrittenQuery);
        System.out.println();

        List<RecallResult> results = vectorRecallService.recall(rewrittenQuery);

        System.out.println("召回数量: " + results.size());
        System.out.println("召回结果:");
        for (int i = 0; i < results.size(); i++) {
            RecallResult result = results.get(i);
            System.out.println((i + 1) + ". [" + result.getRecallType() + "] " +
                    "分数: " + String.format("%.4f", result.getScore()) + " | " +
                    "距离: " + String.format("%.4f", result.getDistance()) + " | " +
                    "标题: " + result.getDocument().getMetadata().get("title") + " | " +
                    "标签: " + result.getDocument().getMetadata().get("tag"));
            System.out.println("   内容: " + truncate(result.getDocument().getText(), 100));
        }
        System.out.println();
    }

    /**
     * 测试3：关键词检索与向量检索融合（RRF）
     */
    @Test
    public void test3_FusionOnly() {
        System.out.println("========== 测试3：融合检索（RRF） ==========");
        System.out.println("查询: " + TEST_QUERY);

        String rewrittenQuery = queryRewriteService.rewrite(TEST_QUERY);
        System.out.println("重写后查询: " + rewrittenQuery);
        System.out.println();

        List<RecallResult> keywordResults = keywordRecallService.recall(rewrittenQuery);
        List<RecallResult> vectorResults = vectorRecallService.recall(rewrittenQuery);

        System.out.println("ES召回数量: " + keywordResults.size());
        System.out.println("向量召回数量: " + vectorResults.size());
        System.out.println();

        List<RecallResult> fusionResults = fusionService.fusion(keywordResults, vectorResults);

        System.out.println("融合后数量: " + fusionResults.size());
        System.out.println("融合结果:");
        for (int i = 0; i < fusionResults.size(); i++) {
            RecallResult result = fusionResults.get(i);
            System.out.println((i + 1) + ". [" + result.getRecallType() + "] " +
                    "RRF分数: " + String.format("%.4f", result.getScore()) + " | " +
                    "标题: " + result.getDocument().getMetadata().get("title") + " | " +
                    "标签: " + result.getDocument().getMetadata().get("tag"));
            System.out.println("   内容: " + truncate(result.getDocument().getText(), 100));
        }
        System.out.println();
    }

    /**
     * 测试4：融合检索并增加Rerank重排
     */
    @Test
    public void test4_FusionWithRerank() {
        System.out.println("========== 测试4：融合检索 + Rerank重排 ==========");
        System.out.println("查询: " + TEST_QUERY);

        String rewrittenQuery = queryRewriteService.rewrite(TEST_QUERY);
        System.out.println("重写后查询: " + rewrittenQuery);
        System.out.println();

        List<RecallResult> keywordResults = keywordRecallService.recall(rewrittenQuery);
        List<RecallResult> vectorResults = vectorRecallService.recall(rewrittenQuery);

        System.out.println("ES召回数量: " + keywordResults.size());
        System.out.println("向量召回数量: " + vectorResults.size());
        System.out.println();

        List<RecallResult> fusionResults = fusionService.fusion(keywordResults, vectorResults);
        System.out.println("融合后数量: " + fusionResults.size());
        System.out.println();

        List<RecallResult> rerankResults = rerankService.rerank(fusionResults, rewrittenQuery);

        System.out.println("Rerank后结果（按finalScore排序）:");
        for (int i = 0; i < rerankResults.size(); i++) {
            RecallResult result = rerankResults.get(i);
            double score = result.getScore() == null ? 0 : result.getScore();
            double rerankScore = result.getRerankScore() == null ? 0 : result.getRerankScore();
            double finalScore = result.getFinalScore() == null ? 0 : result.getFinalScore();

            System.out.println((i + 1) + ". [" + result.getRecallType() + "] " +
                    "RRF: " + String.format("%.4f", score) + " | " +
                    "Rerank: " + String.format("%.4f", rerankScore) + " | " +
                    "Final: " + String.format("%.4f", finalScore) + " | " +
                    "标题: " + result.getDocument().getMetadata().get("title") + " | " +
                    "标签: " + result.getDocument().getMetadata().get("tag"));
            System.out.println("   内容: " + truncate(result.getDocument().getText(), 100));
        }
        System.out.println();
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }
}
