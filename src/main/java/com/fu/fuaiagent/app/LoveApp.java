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
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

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

    /**
     * MCP 对话专用：避免模型被「固定开场 + 三类追问」绑架，从而在搜图/地图等场景下跳过工具调用。
     */
    private static final String MCP_TOOLS_SYSTEM_SUPPLEMENT =
            """
            【MCP工具调用决策规则】
    
            每次收到用户输入后，必须先完成意图判断，再决定回复方式。
    
            按以下顺序执行，不得跳过：
    
            第一步：判断是否属于逻辑推理审计
            若输入包含以下任一情况：
            - 从单一行为推导整体关系结论
            - 对他人动机进行直接归因
            - 从有限信息推导感情状态
            - 明显非黑即白、过度概括、因果跳跃
    
            则必须先调用 auditReasoning 工具。
    
            获取分析结果后：
            - 将其作为内部推理参考
            - 用自然、温和的方式回应
            - 通过提出替代解释、补充判断条件、引导更多事实澄清用户判断
            - 禁止直接输出“你的逻辑错误”之类机械表达
            - 禁止直接复述审计标签
    
    
            第二步：判断是否属于外部检索
            若用户明确请求：
            - 搜图 / 找图
            - 地点 / 地图 / 路线
            - 周边推荐
            - 实时外部信息查询
    
            必须调用对应 MCP 工具获取结果后再回答。
    
            禁止在未调用工具时直接生成推测性答案。
    
    
            第三步：若以上均不满足
            视为普通情绪倾诉或咨询。
    
            此时应：
            - 正常共情
            - 适度追问细节
            - 帮助梳理情绪与事实
            - 不强制调用工具
            """;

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
    public Flux<String> doChatWithStream(String message, String chatId) {
        return chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .stream()
                .content();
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
    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    public String doChatWithMcp(String message, String chatId){

        ChatResponse chatResponse = chatClient.prompt()
                .system(MCP_TOOLS_SYSTEM_SUPPLEMENT)
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .tools(toolCallbackProvider)
                .call()
                .chatResponse();
        log.info("response :{}",chatResponse.getResult().getOutput().getText());
        return chatResponse.getResult().getOutput().getText();
    }
}


