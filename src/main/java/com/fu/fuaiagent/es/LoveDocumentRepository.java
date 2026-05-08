package com.fu.fuaiagent.es;

import com.fu.fuaiagent.es.LoveDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoveDocumentRepository
        extends ElasticsearchRepository<LoveDocument, String> {
}
