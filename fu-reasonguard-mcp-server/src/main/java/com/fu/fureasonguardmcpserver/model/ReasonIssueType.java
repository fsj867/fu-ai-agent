package com.fu.fureasonguardmcpserver.model;
/**
 * 理由问题类型枚举类
 */
public enum ReasonIssueType {
    CAUSAL_JUMP(1,"因果跳跃"),
    HASTY_GENERALIZATION(2,"过度概括"),
    FALSE_DICHOTOMY(3,"非黑即白"),
    UNSUPPORTED_ATTRIBUTION(4,"无依据归因");
    private int code;
    private String description;
    ReasonIssueType(int code, String description) {
        this.code = code;
        this.description = description;
    }
    public int getCode() {
        return code;
    }
    public String getDescription() {
        return description;
    }
}
