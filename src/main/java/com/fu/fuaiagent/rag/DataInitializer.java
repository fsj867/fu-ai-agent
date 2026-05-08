package com.fu.fuaiagent.rag;

import com.fu.fuaiagent.es.LoveDocument;
import com.fu.fuaiagent.es.LoveDocumentRepository;
import com.fu.fuaiagent.rag.reader.LoveAppDocumentLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final VectorStore vectorStore;
    private final LoveAppDocumentLoader loveAppDocumentLoader;
    private final MyKeywordEnricher myKeywordEnricher;
    private final JdbcTemplate pgVectorJdbcTemplate;
    private final ElasticsearchOperations elasticsearchOperations;
    private final LoveDocumentRepository loveDocumentRepository;
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("开始初始化数据");
        List<Document> documents = myKeywordEnricher.enrichDocuments(loveAppDocumentLoader.loadMarkdowns());
        initPgVector(documents);
        initEs(documents);
    }
    // 初始化向量库
    private void initPgVector(List<Document> docs) {
        Integer integer = pgVectorJdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ai_vector_store",
                Integer.class
        );
        if (integer == 0 || integer == null) {

            log.info("开始向数据库中添加数据");
            vectorStore.add(docs);
            log.info("添加数据完成");
        }else {
            log.info("数据库中已存在数据");
        }
    }
    // 初始化ES
    private void initEs(List<Document> docs) {
        boolean exists = elasticsearchOperations.indexOps(LoveDocument.class).exists(); // ES 索引是否存在
        long count = loveDocumentRepository.count(); // ES 中文档数量
        if (!exists || count == 0) {
            log.info("开始向ES中添加数据");
            List<LoveDocument> esDocs = docs.stream().map(this::convert).toList();
            loveDocumentRepository.saveAll(esDocs);
            log.info("es共添加{}", esDocs.size());
        }else{
            log.info("ES中已存在数据");
        }
    }
    private LoveDocument convert(Document document) {
        return LoveDocument.builder()
                .id(document.getMetadata().get("filename") + "::" + document.getMetadata().get("title"))
                .content(document.getText())
                .title((String) document.getMetadata().get("title"))
                .tag((String) document.getMetadata().get("tag"))
                .category((String) document.getMetadata().get("category"))
                .filename((String) document.getMetadata().get("filename"))
                .build();
    }
}
