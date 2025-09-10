package com.example.cms.content.service;
import com.example.cms.content.domain.Content;
import com.example.cms.content.repo.ContentRepository;
import com.example.cms.common.events.ContentEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
@Service
public class ContentService {
  private final ContentRepository repo; private final KafkaTemplate<String, ContentEvent> kafka;
  public ContentService(ContentRepository repo, KafkaTemplate<String, ContentEvent> kafka){ this.repo=repo; this.kafka=kafka; }
  @Transactional public Content create(Content c){
    Content saved=repo.save(c);
    kafka.send("content.events", saved.getId().toString(), new ContentEvent("CREATED", saved.getId(), saved.getTitle(), saved.getLanguage(), Instant.now()));
    return saved;
  }
  @Transactional public Content update(Long id, Content in){
    Content e=repo.findById(id).orElseThrow();
    e.setTitle(in.getTitle()); e.setDescription(in.getDescription()); e.setLanguage(in.getLanguage());
    e.setDurationSeconds(in.getDurationSeconds()); e.setPublishDate(in.getPublishDate()); e.setCategory(in.getCategory()); e.setType(in.getType());
    Content saved=repo.save(e);
    kafka.send("content.events", saved.getId().toString(), new ContentEvent("UPDATED", saved.getId(), saved.getTitle(), saved.getLanguage(), Instant.now()));
    return saved;
  }
  public Content get(Long id){ return repo.findById(id).orElseThrow(); }
  public void delete(Long id){ repo.deleteById(id); kafka.send("content.events", String.valueOf(id), new ContentEvent("DELETED", id, null, null, Instant.now())); }
}
