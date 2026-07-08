package com.fu.fureasonguardmcpserver.model;

import lombok.Data;

import java.util.List;
@Data
public class AuditResponse {
    /**
     * 风险评分
     */
    double riskScore;
    /**
     * reasonguard 检测到的问题
     */
    List<ReasonIssue> issues;
    /**
     * 建议
     */
    String suggestion;
}
