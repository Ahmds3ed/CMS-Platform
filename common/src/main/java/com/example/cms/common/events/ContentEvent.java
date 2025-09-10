package com.example.cms.common.events;
import java.time.Instant;
public record ContentEvent(String eventType, Long contentId, String title, String language, Instant occurredAt) {}
