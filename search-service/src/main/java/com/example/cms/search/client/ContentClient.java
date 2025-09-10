package com.example.cms.search.client;
import com.example.cms.common.dto.ContentDto; import org.springframework.cloud.openfeign.FeignClient; import org.springframework.web.bind.annotation.GetMapping; import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name="content-service", url="${content.service.url:http://localhost:8081}")
public interface ContentClient {
  @GetMapping("/api/v1/contents/{id}") ContentDto getById(@PathVariable("id") Long id);
}
