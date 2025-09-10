package com.example.cms.ingestion.web;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/ingestion")
public class IngestionController {
  @PostMapping("/youtube/{videoId}")
  public String importYoutube(@PathVariable String videoId){
    return "Queued import for video: " + videoId;
  }
}
