package com.fu.fuaiagent;

import cn.hutool.core.util.RandomUtil;
import com.fu.fuaiagent.app.LoveApp;
import com.fu.fuaiagent.app.agent.FuAgent;
import com.fu.fuaiagent.model.dto.RecallResult;
import com.fu.fuaiagent.rag.retriever.VectorRecallService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("local")
public class LoveAppTest {
    @Resource
    private LoveApp loveApp;
    @Resource
    private ChatModel dashscopeChatModel;
    @Resource
    private VectorStore vectorStore;
    @Resource
    private VectorRecallService vectorRecallService;
    @Test
    public void testChat(){
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String answer = loveApp.doChat("我单身，想找对象", chatId);
        //第二轮
        String answer2 = loveApp.doChat("我叫yupi", chatId);
        //第三轮
        String answer3 = loveApp.doChat("谁想找对象", chatId);
    }
    @Test
    public void testReport(){
        String chatId = UUID.randomUUID().toString();
        loveApp.doChatWithLoveReport("我叫yupi，我想找对象", chatId);
    }
    @Test
    public void testRAG(){
        String chatId = UUID.randomUUID().toString();
        loveApp.doChatWithRAG("我叫yupi，我想找对象", chatId);
    }
    @Test
    public void testRAG1(){
        String chatId = UUID.randomUUID().toString();
        loveApp.doChatRAG1("怎么提高魅力", chatId, dashscopeChatModel);
    }
    @Test
    public void testRAG2(){
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("我想找对象")
                        .topK(3)
                        .build()
        );

        System.out.println("召回数量：" + docs.size());

        docs.forEach(doc -> {
            System.out.println("----");
            System.out.println(doc.getText());
        });
    }
    @Test
    public void test1(){
        List<RecallResult> recall = vectorRecallService.recall("我想找对象");
    }
    @Autowired
    private ElasticsearchOperations operations;

    @Test
    void test() {
        System.out.println(operations);
    }
    @Test
    void test2() {
        String chatId = UUID.randomUUID().toString();
        String s = loveApp.doChatRAG_nomal("怎么提高魅力", chatId);
        System.out.println(s);
    }
    @Test
    void doChatWithTools() {
        // 测试联网搜索问题的答案
        testMessage("周末想带女朋友去上海约会，推荐几个适合情侣的小众打卡地？");

        // 测试网页抓取：恋爱案例分析
        testMessage("最近和对象吵架了，看看的其他情侣是怎么解决矛盾的？");

        // 测试资源下载：图片下载
        testMessage("直接下载一张适合做手机壁纸的星空情侣图片为文件");

        // 测试文件操作：保存用户档案
        testMessage("保存我的恋爱档案为文件");

        // 测试 PDF 生成
        testMessage("生成一份‘七夕约会计划’PDF，包含餐厅预订、活动流程和礼物清单");
    }

    private void testMessage(String message) {
        String chatId = UUID.randomUUID().toString();
        String answer = loveApp.doChatWithTools(message, chatId);
        Assertions.assertNotNull(answer);
    }
    @Test
    void doChatWithMcp() {
        String chatId = UUID.randomUUID().toString();
        // 测试地图 MCP
        String message = "我的另一半居住在上海静安区，请帮我找到 5 公里内合适的约会地点";
        String answer =  loveApp.doChatWithMcp(message, chatId);
    }
    @Test
    void doChatWithMcp1() {
        String chatId = UUID.randomUUID().toString();
        // 测试图片搜索 MCP
        String message = "帮我搜索一些哄另一半开心的图片";
        String answer =  loveApp.doChatWithMcp(message, chatId);
        System.out.println(answer);
        Assertions.assertNotNull(answer);
    }
    @Test
    void doChatWithMcp2() {
        String chatId = UUID.randomUUID().toString();
        //测试逻辑判断 MCP
        String message = "我对象不理我，所以他不爱我了";
        String answer =  loveApp.doChatWithMcp(message, chatId);
        System.out.println(answer);
        Assertions.assertNotNull(answer);
    }
    @Resource
    private FuAgent fuAgent;
    @Test
    void doChatWithFuAgent() {
        String chatId = UUID.randomUUID().toString();
        String userPrompt = """
                我的另一半住在上海静安区，请帮我找到5公里内的约会地点，
                并结合一些相关的网络图片，指定一个约会计划，
                以 PDF 格式输出。
                """;
        String answer = fuAgent.run(userPrompt);
        System.out.println(answer);
        Assertions.assertNotNull(answer);
    }

}
