package com.fu.fuaiagent.rag.prompt;

import com.fu.fuaiagent.model.dto.RecallResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromptBuilder {

    public String build(String query, List<RecallResult> docs) {

        String context = docs.stream()
                .map(r -> r.getDocument().getText())
                .reduce("", (a, b) -> a + "\n\n" + b);

        return """
                你是一个专业知识助手，只能根据给定资料回答。
                
                规则：
                1. 只能使用【参考资料】回答
                2. 如果资料不足，必须回答：不知道
                3. 不允许使用外部知识
                4. 每个结论必须对应资料内容
                
                【用户问题】
                %s

                【参考资料】
                %s

                要求：
                - 基于资料回答
                - 不允许编造
                - 如果资料不足就说不知道
                """.formatted(query, context);
    }
}