package com.fu.fureasonguardmcpserver.server;

import com.fu.fureasonguardmcpserver.model.AuditResponse;
import com.fu.fureasonguardmcpserver.model.AuditResult;
import com.fu.fureasonguardmcpserver.model.ReasonIssue;
import com.fu.fureasonguardmcpserver.model.ReasonIssueType;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReasonAuditService {
    private final ChatClient chatClient;

    public ReasonAuditService(ChatModel dashscopeChatModel) {
        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .build();
    }
    public AuditResult audit(String text) {
        String prompt = """ 
                    Analyze logical reasoning issues.
                    
                    Supported categories: 
                    - CAUSAL_JUMP 
                    - HASTY_GENERALIZATION 
                    - FALSE_DICHOTOMY 
                    - UNSUPPORTED_ATTRIBUTION 
                    Input: 
                    {input} 
                    Output requirements: 
                    riskScore: decimal between 0 and 1 
                    issues: 
                    each issue contains: 
                        - type - explanation 
                        - confidence 
                    suggestion: short text 
                    Return raw JSON only. 
                    No markdown. No code block.
                    All explanations and suggestions must be in Chinese.
                    If no obvious reasoning flaw exists,return riskScore below 0.3 and empty issues.
                        """;
        try {
            AuditResponse auditResponse = chatClient.prompt()
                    .user(u-> u.text(prompt)
                            .param("input", text))
                    .call()
                    .entity(AuditResponse.class);
            return new AuditResult(
                    auditResponse.getRiskScore(),
                    auditResponse.getIssues(),
                    auditResponse.getSuggestion()
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new AuditResult(0, List.of(), "暂时无法提供分析");
        }

    }


}
