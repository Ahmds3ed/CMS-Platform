package com.example.cms.media.web;
import org.springframework.web.bind.annotation.*;
record PresignRequest(String bucket,String objectKey,String mimeType) {}
record PresignResponse(String url) {}
@RestController @RequestMapping("/api/v1/media")
public class MediaController {
  @PostMapping("/presign")
  public PresignResponse presign(@RequestBody PresignRequest req){
    return new PresignResponse("http://minio.local/upload/" + req.objectKey());
  }
}
