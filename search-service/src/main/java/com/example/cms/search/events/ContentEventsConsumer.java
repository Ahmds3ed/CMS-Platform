package com.example.cms.search.events;
import com.example.cms.common.events.ContentEvent; import com.example.cms.search.service.SearchIndexer; import org.springframework.kafka.annotation.KafkaListener; import org.springframework.stereotype.Component;
@Component public class ContentEventsConsumer {
  private final SearchIndexer indexer; public ContentEventsConsumer(SearchIndexer i){this.indexer=i;}
  @KafkaListener(topics="content.events", groupId="search-service")
  public void onEvent(ContentEvent evt){
    switch (evt.eventType()){
      case "CREATED","UPDATED" -> indexer.upsert(evt.contentId());
      case "DELETED" -> indexer.delete(evt.contentId());
      default -> {}
    }
  }
}
