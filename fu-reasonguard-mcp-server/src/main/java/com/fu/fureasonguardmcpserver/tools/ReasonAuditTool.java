package com.fu.fureasonguardmcpserver.tools;


import com.fu.fureasonguardmcpserver.model.AuditResult;
import com.fu.fureasonguardmcpserver.server.ReasonAuditService;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import cn.hutool.json.JSONUtil;
@Component
public class ReasonAuditTool {
    @Resource
    private ReasonAuditService reasonAuditService;
    @Tool(description = "Analyze logical reasoning issues in text")
    public String auditReasoning(
            @ToolParam(description = "User input text") String text) {
        AuditResult audit = reasonAuditService.audit(text);
        return JSONUtil.toJsonStr(audit);
    }
}
