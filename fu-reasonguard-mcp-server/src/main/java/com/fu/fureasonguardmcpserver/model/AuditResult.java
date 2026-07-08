package com.fu.fureasonguardmcpserver.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditResult {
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
