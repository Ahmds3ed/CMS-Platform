package com.example.cms.search.web;
import com.example.cms.search.model.ContentDocument;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/search")
public class SearchController {
  private final ElasticsearchOperations operations;
  public SearchController(ElasticsearchOperations ops){ this.operations=ops; }
  @GetMapping
  public SearchResponse search(@RequestParam String q, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size){
    var query = NativeQuery.builder()
      .withQuery(qry -> qry.multiMatch(mm -> mm.query(q).fields("title^3","description","category","language")))
      .withPageable(PageRequest.of(page,size)).build();
    SearchHits<ContentDocument> hits = operations.search(query, ContentDocument.class);
    List<ContentDocument> items = hits.getSearchHits().stream().map(SearchHit::getContent).toList();
    return new SearchResponse(hits.getTotalHits(), items);
  }
  public record SearchResponse(long total, java.util.List<ContentDocument> items) {}
}
