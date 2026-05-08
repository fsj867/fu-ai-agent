package com.fu.fuaiagent.rag.reader;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class LoveAppDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;
    public LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }
    public List<Document> loadMarkdowns() {
        List<Document> documents = new ArrayList<>();
        try {
            Resource [] resources = resourcePatternResolver.getResources("classpath:document/*.md");
        for (Resource resource : resources) {

            String filename = resource.getFilename();
            log.info("正在解析: {}", filename);
            //Markdown解析配置
            MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                    .withHorizontalRuleCreateDocument(true) // 水平线创建文档
                    .withIncludeCodeBlock(false) // 不包含代码块
                    .withIncludeBlockquote(false) // 不包含引言
                    .withAdditionalMetadata("filename", filename) // 添加元数据filename
                    .build();
            //读取markdown文件
            MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);
            List<Document> read = markdownDocumentReader.read();
            documents.addAll(read);
        }}catch (IOException e){
            log.error("读取markdown文件失败",e);
        }
        log.info("共加载{}个markdown文件",documents.size());
        return documents;
    }

}
