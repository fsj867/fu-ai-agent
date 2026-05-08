package com.fu.fuaiagent.advisor;

import com.fu.fuaiagent.service.ChatMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@RequiredArgsConstructor
public class MyMemoryChatMemory implements ChatMemory {
    private final ChatMemoryService chatMemoryService;
    @Override
    public void add(String conversationId, List<Message> messages) {
           for (Message message : messages){
               chatMemoryService.saveContext(conversationId,message.getMessageType().getValue(), message.getText());
           }
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        return chatMemoryService.getContext(conversationId).stream()
                .limit(lastN)
                .<Message>map(message ->
                    switch (message.getRole()){
                        case "user" -> new UserMessage(message.getContent());
                        case "assistant" -> new AssistantMessage(message.getContent());
                        case "system" -> new SystemMessage(message.getContent());
                        default -> throw new IllegalStateException("Unexpected value: " + message.getRole());
                    }
                ).toList();
    }

    @Override
    public void clear(String conversationId) {
            chatMemoryService.clearContext(conversationId);
    }
}
