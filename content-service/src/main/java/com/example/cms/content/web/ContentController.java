package com.example.cms.content.web;
import com.example.cms.content.domain.Content; import com.example.cms.content.service.ContentService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/contents")
public class ContentController {
  private final ContentService service; public ContentController(ContentService s){this.service=s;}
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public Content create(@Valid @RequestBody Content c){ return service.create(c); }
  @PutMapping("/{id}") public Content update(@PathVariable Long id, @Valid @RequestBody Content c){ return service.update(id,c); }
  @GetMapping("/{id}") public Content get(@PathVariable Long id){ return service.get(id); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){ service.delete(id); }
}
