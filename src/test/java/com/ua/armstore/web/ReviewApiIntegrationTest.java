package com.ua.armstore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.armstore.AbstractIntegrationTest;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.repository.mongo.ReviewRepository;
import com.ua.armstore.web.dto.EquipmentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ПЗ 2.6: наскрізний тест відгуків — реальні PostgreSQL (спорядження) і MongoDB (відгуки)
 * у Testcontainers. Автономний: перед кожним тестом чистимо ОБИДВА сховища, кожен тест
 * сам створює спорядження й відгуки та перевіряє лише їх.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReviewApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EquipmentRepository equipment;
    @Autowired private ReviewRepository reviews;

    @BeforeEach
    void clear() {
        equipment.deleteAll();   // PostgreSQL
        reviews.deleteAll();     // MongoDB
    }

    private long givenEquipment() throws Exception {
        EquipmentRequest request = new EquipmentRequest("Стіл Pro Table", "IronGrip",
                new BigDecimal("18500.00"), "Столи", "Сталь", 55.0, "/images/x.jpg", "Опис", "Обидві");
        String body = mockMvc.perform(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private String addReview(long equipmentId, String author, int rating, String text) throws Exception {
        String json = """
                { "author": "%s", "rating": %d, "text": "%s", "usedFor": "тренування" }
                """.formatted(author, rating, text);
        String body = mockMvc.perform(post("/api/equipment/" + equipmentId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asText();
    }

    @Test
    void addAndList_newestFirst() throws Exception {
        long id = givenEquipment();
        addReview(id, "Іван", 4, "Надійний стіл");
        Thread.sleep(5);   // різний createdAt
        addReview(id, "Олег", 5, "Найкращий стіл");

        mockMvc.perform(get("/api/equipment/" + id + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Олег"))
                .andExpect(jsonPath("$[0].equipmentId").value(id))
                .andExpect(jsonPath("$[0].usedFor").value("тренування"));
    }

    @Test
    void add_toMissingEquipment_returns404_andNothingSaved() throws Exception {
        mockMvc.perform(post("/api/equipment/999999/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"author\": \"Іван\", \"rating\": 5, \"text\": \"Текст\" }"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        assertThat(reviews.count()).isZero();
    }

    @Test
    void add_invalid_returns400() throws Exception {
        long id = givenEquipment();

        mockMvc.perform(post("/api/equipment/" + id + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"author\": \"Іван\", \"rating\": 6, \"text\": \"\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(2));   // rating і text
    }

    @Test
    void reply_isNestedInsideReview_andFoundByNestedField() throws Exception {
        long id = givenEquipment();
        String reviewId = addReview(id, "Іван", 4, "Чи підійде для лівші?");
        addReview(id, "Олег", 5, "Без відповідей");

        mockMvc.perform(post("/api/reviews/" + reviewId + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"author\": \"Магазин\", \"text\": \"Так, стіл універсальний\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.replies.length()").value(1))
                .andExpect(jsonPath("$.replies[0].author").value("Магазин"));

        mockMvc.perform(get("/api/reviews").param("replyAuthor", "Магазин"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(reviewId));
    }

    @Test
    void delete_thenSecondDeleteReturns404() throws Exception {
        long id = givenEquipment();
        String reviewId = addReview(id, "Іван", 3, "Нормально");

        mockMvc.perform(delete("/api/reviews/" + reviewId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/reviews/" + reviewId)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/equipment/" + id + "/reviews"))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
