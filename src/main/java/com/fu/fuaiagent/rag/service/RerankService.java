package com.fu.fuaiagent.rag.service;

import com.fu.fuaiagent.model.dto.RecallResult;
import com.fu.fuaiagent.model.dto.RerankResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RerankService {

    public  List<RecallResult> rerank(List<RecallResult> recallResults) {
        return recallResults.stream()
                .sorted((RecallResult a, RecallResult b) ->
                        Double.compare(
                                b.getFinalScore() == null ? 0.0 : b.getFinalScore(),
                                a.getFinalScore() == null ? 0.0 : a.getFinalScore()
                        )
                )
                .toList();
    }
}
