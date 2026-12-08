package com.ua.armstore.web.dto;

import java.time.Instant;
import java.util.List;

/** Вихідний DTO відгуку (назовні — DTO, а не документ Mongo). */
public record ReviewDto(String id, Long equipmentId, String author, int rating, String text,
                        String usedFor, Instant createdAt, List<ReplyDto> replies) {

    public record ReplyDto(String author, String text, Instant createdAt) {
    }
}
