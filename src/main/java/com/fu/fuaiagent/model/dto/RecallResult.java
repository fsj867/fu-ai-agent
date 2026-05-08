package com.fu.fuaiagent.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.document.Document;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecallResult {

    private Document document; //召回的文档

    private Double score; //召回的得分

    private String recallType; //召回类型

    private Double distance; //召回距离

    private Double rerankScore; //重排得分

    private Double finalScore; //最终得分
}
