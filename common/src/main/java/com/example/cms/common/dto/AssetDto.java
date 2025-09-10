package com.example.cms.common.dto;

import jakarta.validation.constraints.NotBlank;

public record AssetDto(Long id, @NotBlank String assetType, @NotBlank String objectKey, String mimeType) {}
