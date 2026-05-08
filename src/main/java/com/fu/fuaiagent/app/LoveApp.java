package com.fu.fuaiagent.app;

import com.fu.fuaiagent.advisor.MyLoggerAdvisor;
import com.fu.fuaiagent.advisor.MyMemoryChatMemory;
import com.fu.fuaiagent.advisor.ReReadingAdvisor;
import com.fu.fuaiagent.model.dto.RecallResult;
import com.fu.fuaiagent.rag.RetrievalPipeline;
import com.fu.fuaiagent.rag.prompt.PromptBuilder;
import com.fu.fuaiagent.service.ChatMemoryService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class LoveApp {

    @Resource
    private VectorStore vectorStore;
    @Resource
    private ToolCallback[] allTools;
    record LoveReport(String title, List<String>suggestions) {};// 定义一个LoveReport类
    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    private final ChatClient chatClient;
    @Resource
    private RetrievalPipeline retrievalPipeline;
    @Resource
    private PromptBuilder promptBuilder;
    // 构造函数注入ChatClient
    public LoveApp(ChatModel dashscopeChatModel, MyMemoryChatMemory myMemoryChatMemory){

        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(new MessageChatMemoryAdvisor(myMemoryChatMemory),
                        new MyLoggerAdvisor()
                )
                .build();

    }
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId) // 设置会话ID
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)) // 设置会话历史记录长度
                .call()
                .chatResponse();
        log.info("response :{}",chatResponse.getResult().getOutput().getText());
        return chatResponse.getResult().getOutput().getText();
    }
    
    public LoveReport doChatWithLoveReport(String message, String chatId) {
        LoveReport loveReport = chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT + "每次输出后都要输出结果，标题为{用户名}的恋爱报告，内容为建议列表")
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(LoveReport.class);
        log.info("response :{}",loveReport);
        return loveReport;
    }

    public String doChatWithRAG(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).searchRequest(
                        SearchRequest.builder().similarityThreshold(0.7).topK(3).build()
                ).build()) //应用知识库问答
                .call()
                .chatResponse();
        return chatResponse.getResult().getOutput().getText();
    }

    public String doChatRAG1(String message, String chatId, ChatModel dashscopeChatModel){
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .advisors(RetrievalAugmentationAdvisor.builder()
                        .queryTransformers(RewriteQueryTransformer.builder().
                                chatClientBuilder(ChatClient.builder(dashscopeChatModel))
                                .build()) //查询转换 优化查询
                        .documentRetriever(VectorStoreDocumentRetriever.builder()
                                .vectorStore(vectorStore)
                                .similarityThreshold(0.5)
                                .topK(3)
                                .build())//文档检索 提高检索准确度
                        .documentJoiner(documentsForQuery -> {
                            return documentsForQuery.values().stream()
                                    .flatMap(Collection::stream)
                                    .flatMap(Collection::stream)
                                    .distinct()
                                    .toList();
                        })//文档合并
                        .queryAugmenter(ContextualQueryAugmenter.builder()
                                .allowEmptyContext(true)
                                .build())//上下文增强
                        .build())
                .call().chatResponse();
        return chatResponse.getResult().getOutput().getText();
    }
    public String doChatRAG_nomal(String message, String chatId){
        List<RecallResult> recallResults = retrievalPipeline.recall(message);
        String prompt = promptBuilder.build(message, recallResults);
        return chatClient.prompt()
                .user(prompt)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse()
                .getResult().getOutput().getText();
    }
    public String doChatWithTools(String message, String chatId){
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .tools(allTools)
                .call()
                .chatResponse();
        log.info("response :{}",chatResponse.getResult().getOutput().getText());
        return chatResponse.getResult().getOutput().getText();
    }
}


