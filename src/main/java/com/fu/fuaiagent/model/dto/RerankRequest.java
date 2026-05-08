package com.fu.fuaiagent.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class RerankRequest {
    private String model = "gte-rerank";
    private String query;
    private List<String> documents;
}