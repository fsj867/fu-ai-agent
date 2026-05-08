package com.fu.fuaiagent.es;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "love_knowledge")
public class LoveDocument {

    @Id
    private String id;

    private String content;

    private String title;

    private String category;

    private String filename;

    private String tag;
}
