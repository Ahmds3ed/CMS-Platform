package com.example.cms.search.config;

import com.example.cms.search.model.ContentDocument;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;

@Configuration
public class ElasticsearchIndexConfig {

  private final ElasticsearchOperations operations;

  public ElasticsearchIndexConfig(ElasticsearchOperations operations) { this.operations = operations; }

  @EventListener(ApplicationReadyEvent.class)
  public void createIndexIfNeeded() {
    try {
      IndexOperations idx = operations.indexOps(ContentDocument.class);
      if (!idx.exists()) {
        idx.create();
        idx.putMapping(idx.createMapping(ContentDocument.class));
      }
    } catch (Exception e) {
      // Log to stdout in this scaffold; in prod use a logger
      System.out.println("Elasticsearch index init skipped or failed: " + e.getMessage());
    }
  }
}
