package com.example.cms.common.dto;

import java.time.Instant;
import java.util.List;
import jakarta.validation.constraints.*;

public record ContentDto(
  Long id,
  @NotBlank String title,
  String description,
  @NotBlank String type,
  @Pattern(regexp="^[a-z]{2}(-[A-Z]{2})?$") String language,
  @PositiveOrZero Integer durationSeconds,
  Instant publishDate,
  String category,
  List<AssetDto> assets
) {}
