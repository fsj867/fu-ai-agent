package com.fu.fuaiagent;

import com.fu.fuaiagent.tools.FileOperationTool;
import com.fu.fuaiagent.tools.WebSearchTool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("local")
public class ToolsTests {
        @Test
        public void testReadFile() {
            FileOperationTool tool = new FileOperationTool();
            String fileName = "111.txt";
            String result = tool.readFile(fileName);
            assertNotNull(result);
        }

        @Test
        public void testWriteFile() {
            FileOperationTool tool = new FileOperationTool();
            String fileName = "111.txt";
            String content = "111";
            String result = tool.writeFile(content, fileName);
            assertNotNull(result);
        }
        @Value("${spring.search-api.api-key}")
        private String apiKey;
        @Test
        public void testSearch(){
            WebSearchTool tool = new WebSearchTool(apiKey);
            String s = tool.searchWeb("如何提高魅力");
            System.out.println(s);
        }



}
