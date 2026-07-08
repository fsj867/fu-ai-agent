package com.fu.fureasonguardmcpserver;

import com.fu.fureasonguardmcpserver.tools.ReasonAuditTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FuReasonguardMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FuReasonguardMcpServerApplication.class, args);
    }
    @Bean
    public ToolCallbackProvider toolCallbackProvider(ReasonAuditTool reasonAuditTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(reasonAuditTool).build();
    }
}
