package com.fu.fuaiagent.rag.service;

import com.fu.fuaiagent.model.dto.RecallResult;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
// 融合服务
@Component
public class FusionService {
    int MAX_SIZE = 10;
    public List<RecallResult> fusion(List<RecallResult>esResults, List<RecallResult>vectorResults){
        Map<String, RecallResult> resultMap = new HashMap<>();
        for(int i = 0; i<esResults.size(); i++){
            RecallResult recallResult = esResults.get(i);
            String key = getkey(recallResult);
            double score = (double) 1 /(i+MAX_SIZE+1);
            merge(resultMap,key,recallResult,score,"es");

        }
        for(int i = 0; i<vectorResults.size(); i++){
            RecallResult recallResult = vectorResults.get(i);
            String key = getkey(recallResult);
            double score = (double) 1 /(i+MAX_SIZE+1);
            merge(resultMap,key,recallResult,score,"vector");
        }
        return resultMap.values().stream().sorted((a,b) -> Double.compare(b.getScore(),a.getScore())).toList();

    }
    private String getkey(RecallResult recallResult){
        return recallResult.getDocument().getMetadata().get("filename") + "::" + recallResult.getDocument().getMetadata().get("title");
    }
    private void merge(Map<String,RecallResult> resultMap,String key,RecallResult recallResult, double score,String type){
        RecallResult result = resultMap.get(key);
        if(result == null){
            RecallResult newResult = RecallResult.builder()
                    .document(recallResult.getDocument())
                    .score(score)
                    .recallType(type)
                    .build();
            resultMap.put(key,newResult);
        }else {
            result.setScore(result.getScore() + score);

        }
    }
}
