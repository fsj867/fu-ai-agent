package com.fu.fureasonguardmcpserver;

import com.fu.fureasonguardmcpserver.model.AuditResult;
import com.fu.fureasonguardmcpserver.tools.ReasonAuditTool;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class test {
    @Resource
    private ReasonAuditTool reasonAuditTool;
    @Test
    public void test(){
        String auditResult = reasonAuditTool.auditReasoning("她没回我消息，所以她讨厌我");
        System.out.println(auditResult);
    }

}
