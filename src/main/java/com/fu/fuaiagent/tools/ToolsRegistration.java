package com.fu.fuaiagent.tools;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbacks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * 注册工具类
 */
@Configuration
public class ToolsRegistration {
    /**
     * 搜索 API 的 API Key
     */
    @Value("${spring.search-api.api-key}")
    private String apiKey;

    @Bean
    public ToolCallback[] allTools(){
        FileOperationTool fileOperationTool = new FileOperationTool(); // 文件操作工具
        PDFGenerationTool pdfGenerationTool = new PDFGenerationTool(); // PDF 生成工具
        ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool(); // 资源下载工具
        WebScrapingTool webScrapingTool = new WebScrapingTool(); // 网页爬取工具
        WebSearchTool webSearchTool = new WebSearchTool(apiKey); // 百度搜索工具
        TerminateTool terminateTool = new TerminateTool(); // 终止工具
        return ToolCallbacks.from(
                fileOperationTool,
                pdfGenerationTool,
                resourceDownloadTool,
                webScrapingTool,
                webSearchTool,
                terminateTool
        );
    }
}
