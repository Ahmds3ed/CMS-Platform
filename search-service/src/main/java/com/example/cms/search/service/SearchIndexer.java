package com.example.cms.search.service;

import com.example.cms.common.dto.AssetDto;
import com.example.cms.common.dto.ContentDto;
import com.example.cms.search.client.ContentClient;
import com.example.cms.search.model.ContentDocument;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchIndexer {
  private final ElasticsearchOperations operations;
  private final ContentClient contentClient;

  public SearchIndexer(ElasticsearchOperations operations, ContentClient contentClient) {
    this.operations = operations; this.contentClient = contentClient;
  }

  public void upsert(Long id){
    ContentDto dto = contentClient.getById(id);
    List<String> assetKeys = dto.assets()==null ? List.of() :
            dto.assets().stream().map(AssetDto::objectKey).toList();
    ContentDocument doc = new ContentDocument(
        dto.id(),
        dto.title(),
        dto.description(),
        dto.type(),
        dto.language(),
        dto.durationSeconds(),
        dto.publishDate(),
        dto.category(),
        assetKeys
    );
    operations.save(doc);
  }

  public void delete(Long id){ operations.delete(id.toString(), ContentDocument.class); }
}
