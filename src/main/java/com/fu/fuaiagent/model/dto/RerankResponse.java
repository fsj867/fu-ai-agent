package com.fu.fuaiagent.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class RerankResponse {
    private List<Result> results;

    @Data
    public static class Result {
        private int index;
        private double relevance_score;
    }
}