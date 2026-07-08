package com.fu.fureasonguardmcpserver.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReasonIssue {
    /*
     * 问题类型
     */
    private ReasonIssueType type;
    /*
     * 问题解释
     */
    private String explanation;
    /*
     * 置信度
     */
    private double confidence;
}
