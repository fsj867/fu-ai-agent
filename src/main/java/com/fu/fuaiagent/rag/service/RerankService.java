package com.fu.fuaiagent.rag.service;

import com.fu.fuaiagent.model.dto.RecallResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class RerankService {

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;

    private static final String RERANK_URL = "https://dashscope.aliyuncs.com/api/v1/services/rerank/text-rerank/text-rerank";

    public List<RecallResult> rerank(List<RecallResult> recallResults, String query) {
        if (recallResults == null || recallResults.isEmpty()) {
            return recallResults;
        }

        try {
            List<String> documents = recallResults.stream()
                    .map(result -> result.getDocument().getText())
                    .collect(Collectors.toList());

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gte-rerank-v2");
            
            Map<String, Object> input = new HashMap<>();
            input.put("query", query);
            input.put("documents", documents);
            requestBody.put("input", input);
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("top_n", documents.size());
            parameters.put("return_documents", false);
            requestBody.put("parameters", parameters);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(RERANK_URL, entity, Map.class);

            if (response != null && response.containsKey("output")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> output = (Map<String, Object>) response.get("output");
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> results = (List<Map<String, Object>>) output.get("results");

                if (results != null) {
                    Map<Integer, Double> scoreMap = new HashMap<>();
                    for (Map<String, Object> result : results) {
                        int index = ((Number) result.get("index")).intValue();
                        double relevanceScore = ((Number) result.get("relevance_score")).doubleValue();
                        scoreMap.put(index, relevanceScore);
                    }

                    return applyRerankScores(recallResults, scoreMap);
                }
            }
        } catch (Exception e) {
            log.warn("Rerank API failed: {}, using fallback scoring", e.getMessage());
        }

        return applyFallbackRerank(recallResults, query);
    }

    private List<RecallResult> applyRerankScores(List<RecallResult> results, Map<Integer, Double> scoreMap) {
        List<RecallResult> rerankedResults = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            RecallResult result = results.get(i);
            Double rerankScore = scoreMap.getOrDefault(i, 0.0);
            result.setRerankScore(rerankScore);

            double originalScore = result.getScore() == null ? 0 : result.getScore();
            double finalScore = originalScore * 0.3 + rerankScore * 0.7;
            result.setFinalScore(finalScore);

            rerankedResults.add(result);
        }

        return rerankedResults.stream()
                .sorted((a, b) -> Double.compare(
                        b.getFinalScore() == null ? 0.0 : b.getFinalScore(),
                        a.getFinalScore() == null ? 0.0 : a.getFinalScore()
                ))
                .collect(Collectors.toList());
    }

    private List<RecallResult> applyFallbackRerank(List<RecallResult> results, String query) {
        log.info("Using fallback rerank based on keyword matching");
        
        List<RecallResult> rerankedResults = new ArrayList<>();
        String[] keywords = query.toLowerCase().split("\\s+");
        
        for (RecallResult result : results) {
            double originalScore = result.getScore() == null ? 0 : result.getScore();
            double rerankScore = calculateKeywordRelevance(result, keywords);
            
            result.setRerankScore(rerankScore);
            double finalScore = originalScore * 0.3 + rerankScore * 0.7;
            result.setFinalScore(finalScore);
            
            rerankedResults.add(result);
        }

        return rerankedResults.stream()
                .sorted((a, b) -> Double.compare(
                        b.getFinalScore() == null ? 0.0 : b.getFinalScore(),
                        a.getFinalScore() == null ? 0.0 : a.getFinalScore()
                ))
                .collect(Collectors.toList());
    }

    private double calculateKeywordRelevance(RecallResult result, String[] keywords) {
        String content = result.getDocument().getText().toLowerCase();
        String title = ((String) result.getDocument().getMetadata().getOrDefault("title", "")).toLowerCase();
        String tag = ((String) result.getDocument().getMetadata().getOrDefault("tag", "")).toLowerCase();
        
        int matchCount = 0;
        for (String keyword : keywords) {
            if (content.contains(keyword)) matchCount++;
            if (title.contains(keyword)) matchCount += 2;
            if (tag.contains(keyword)) matchCount += 2;
        }
        
        return Math.min(matchCount / (double) (keywords.length * 3), 1.0);
    }
}
