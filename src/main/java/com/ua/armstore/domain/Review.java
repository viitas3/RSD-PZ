package com.ua.armstore.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * ПЗ 2.6: відгук на спорядження — ДОКУМЕНТ у MongoDB (колекція equipment_reviews).
 *
 * @Document — клас зберігається як документ Mongo; @Id мапиться на поле _id (рядок, генерує Mongo).
 * equipmentId — посилання на Equipment у PostgreSQL. Це ЗВИЧАЙНЕ поле, а не зовнішній ключ:
 * між різними СУБД ключів немає, тож існування спорядження перевіряє сервіс.
 * replies — ВКЛАДЕНІ документи (відповіді) в тому самому документі, без окремої таблиці й JOIN.
 */
@Document("equipment_reviews")
public class Review {

    @Id
    private String id;
    private Long equipmentId;
    private String author;
    private int rating;            // 1..5
    private String text;
    private String usedFor;        // для чого використовували (необов'язково): «тренування», «змагання»...
    private Instant createdAt;
    private List<Reply> replies = new ArrayList<>();

    public Review() {
    }

    public Review(String id, Long equipmentId, String author, int rating, String text,
                  String usedFor, Instant createdAt) {
        this.id = id;
        this.equipmentId = equipmentId;
        this.author = author;
        this.rating = rating;
        this.text = text;
        this.usedFor = usedFor;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getUsedFor() { return usedFor; }
    public void setUsedFor(String usedFor) { this.usedFor = usedFor; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<Reply> getReplies() { return replies; }
    public void setReplies(List<Reply> replies) { this.replies = replies; }

    /** Вкладений документ — відповідь на відгук (окремого @Id не має, живе всередині Review). */
    public static class Reply {
        private String author;
        private String text;
        private Instant createdAt;

        public Reply() {
        }

        public Reply(String author, String text, Instant createdAt) {
            this.author = author;
            this.text = text;
            this.createdAt = createdAt;
        }

        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}
