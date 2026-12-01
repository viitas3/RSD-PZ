package com.ua.armstore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.web.dto.EquipmentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * НАСКРІЗНИЙ інтеграційний тест: @SpringBootTest піднімає весь застосунок із РЕАЛЬНИМИ
 * бінами (контролер → сервіс → маппер → репозиторій), нічого не мокається.
 *
 * Тести АВТОНОМНІ: перед кожним сховище очищається, і кожен тест сам створює потрібні
 * дані через API — не покладається на сидер і не залежить від інших тестів.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EquipmentApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EquipmentRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();   // чистий старт
    }

    /** Створює товар через POST і повертає його реальний id. */
    private long givenEquipment(String name, String category) throws Exception {
        return givenEquipment(name, category, "Обидві");
    }

    private long givenEquipment(String name, String category, String hand) throws Exception {
        EquipmentRequest request = new EquipmentRequest(name, "IronGrip", new BigDecimal("500.00"),
                category, "Сталь", 1.0, "/images/x.jpg", "Опис", hand);
        String body = mockMvc.perform(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void list_returnsExactlyWhatTestCreated() throws Exception {
        givenEquipment("Товар A", "Столи");
        givenEquipment("Товар B", "Ремені");

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filterByCategory_throughAllLayers() throws Exception {
        givenEquipment("Стіл", "Столи");
        givenEquipment("Ремінь", "Ремені");

        mockMvc.perform(get("/api/equipment").param("category", "столи"))   // без урахування регістру
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Стіл"));
    }

    @Test
    void filterByHand_andCombinedWithCategory() throws Exception {
        givenEquipment("Ремінь правий", "Ремені", "Права");
        givenEquipment("Ремінь лівий", "Ремені", "Ліва");
        givenEquipment("Стіл", "Столи", "Обидві");

        mockMvc.perform(get("/api/equipment").param("hand", "права"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ремінь правий"));

        mockMvc.perform(get("/api/equipment").param("category", "Ремені").param("hand", "Ліва"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ремінь лівий"));
    }

    @Test
    void fullCycle_createReadUpdateDelete() throws Exception {
        long id = givenEquipment("Рукоятка", "Рукоятки");

        mockMvc.perform(get("/api/equipment/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Рукоятка"));

        EquipmentRequest update = new EquipmentRequest("Рукоятка v2", "ArmForce",
                new BigDecimal("650.00"), "Рукоятки", "Гума", 0.5, "/images/x.jpg", "Новий опис", "Права");
        mockMvc.perform(put("/api/equipment/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Рукоятка v2"))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.hand").value("Права"));

        mockMvc.perform(delete("/api/equipment/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/equipment/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getMissing_returns404WithErrorBody() throws Exception {
        mockMvc.perform(get("/api/equipment/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createInvalid_returns400ThroughRealValidation() throws Exception {
        mockMvc.perform(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"name\": \"\", \"brand\": \"X\", \"price\": -1, \"category\": \"Столи\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }
}
