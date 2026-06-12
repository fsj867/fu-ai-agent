package com.fu.fuaiagent.rag.retriever;

import com.fu.fuaiagent.es.LoveDocument;
import com.fu.fuaiagent.model.dto.RecallResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class KeywordRecallService {

    private final ElasticsearchOperations elasticsearchOperations;

    public List<RecallResult> recall(String query) {

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .should(s -> s.match(m -> m.field("content").query(query)))
                        .should(s -> s.match(m -> m.field("tag").query(query).boost(3.0f)))
                ))
                .withMaxResults(10)
                .build();
        SearchHits<LoveDocument> search = elasticsearchOperations.search(nativeQuery, LoveDocument.class);

        List<RecallResult> recallResults = search.stream().map(hit -> {
            LoveDocument loveDocument = hit.getContent();
            Document document = Document.builder().text(loveDocument.getContent())
                    .metadata(Map.of(
                            "filename", loveDocument.getFilename(),
                            "title", loveDocument.getTitle(),
                            "tag", loveDocument.getTag()
                    ))
                    .build();
            double normalizedScore = hit.getScore() / (hit.getScore() + 1.0);
            return RecallResult.builder()
                    .document(document)
                    .recallType("es")
                    .score(normalizedScore)
                    .build();
        }).toList();
        return recallResults;
    }

}
