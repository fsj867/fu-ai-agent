package com.fu.fuaiagent.rag;

import com.fu.fuaiagent.rag.reader.LoveAppDocumentLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class PgVectorConfig {
    @Qualifier("pgVectorJdbcTemplate")
    private final JdbcTemplate pgVectorJdbcTemplate;
    private final EmbeddingModel dashscopeEmbeddingModel;
    private final LoveAppDocumentLoader loveAppDocumentLoader;
    private final MyKeywordEnricher myKeywordEnricher;
    @Bean
    public VectorStore vectorStore() {
        PgVectorStore pgVectorStore = PgVectorStore.builder(
                        pgVectorJdbcTemplate,
                        dashscopeEmbeddingModel
                )
                .vectorTableName("ai_vector_store")
                .dimensions(1536)
                .initializeSchema(true)
                .build();

        return pgVectorStore;
    }
}