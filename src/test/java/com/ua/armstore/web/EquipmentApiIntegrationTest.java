package com.ua.armstore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.armstore.AbstractIntegrationTest;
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
 * бінами (контролер → сервіс → маппер → JPA-репозиторій → PostgreSQL у Testcontainers),
 * нічого не мокається.
 *
 * Тести АВТОНОМНІ: перед кожним сховище очищається, і кожен тест сам створює потрібні
 * дані через API — не покладається на сидер і не залежить від інших тестів.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EquipmentApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EquipmentRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();   // чистий старт: прибираємо і seed-дані Liquibase
    }

    /** Створює товар через POST і повертає його реальний id. */
    private long givenEquipment(String name, String category) throws Exception {
        return givenEquipment(name, category, "Обидві");
    }

    private long givenEquipment(String name, String category, String hand) throws Exception {
        return givenEquipment(name, category, hand, new BigDecimal("500.00"));
    }

    private long givenEquipment(String name, String category, String hand, BigDecimal price)
            throws Exception {
        EquipmentRequest request = new EquipmentRequest(name, "IronGrip", price,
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

    // ---------------- ПЗ 2.3: пагінація, сортування, VIEW, функція ----------------

    @Test
    void page_returnsRequestedSizeAndMetadata() throws Exception {
        for (int i = 1; i <= 25; i++) {
            givenEquipment("Товар " + i, "Рукоятки");
        }

        mockMvc.perform(get("/api/equipment/page").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));

        // остання сторінка неповна: 25 = 10 + 10 + 5
        mockMvc.perform(get("/api/equipment/page").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5));
    }

    @Test
    void page_sortsByPriceDesc() throws Exception {
        givenEquipment("Дешевий", "Ремені", "Обидві", new BigDecimal("100.00"));
        givenEquipment("Дорогий", "Ремені", "Обидві", new BigDecimal("9000.00"));
        givenEquipment("Середній", "Ремені", "Обидві", new BigDecimal("700.00"));

        mockMvc.perform(get("/api/equipment/page").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Дорогий"))
                .andExpect(jsonPath("$.content[1].name").value("Середній"))
                .andExpect(jsonPath("$.content[2].name").value("Дешевий"));
    }

    @Test
    void page_withFilter_countsOnlyMatching() throws Exception {
        givenEquipment("Стіл 1", "Столи");
        givenEquipment("Стіл 2", "Столи");
        givenEquipment("Ремінь", "Ремені");

        mockMvc.perform(get("/api/equipment/page").param("category", "СТОЛИ").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void page_sortByUnknownField_returns400() throws Exception {
        mockMvc.perform(get("/api/equipment/page").param("sort", "abc,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void budgetView_returnsOnlyCheaperThan1000_sortedByPrice() throws Exception {
        givenEquipment("Дешевий", "Ремені", "Обидві", new BigDecimal("300.00"));
        givenEquipment("Дорогий", "Столи", "Обидві", new BigDecimal("5000.00"));
        givenEquipment("Майже 1000", "Ремені", "Обидві", new BigDecimal("999.00"));

        mockMvc.perform(get("/api/equipment/budget"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Дешевий"))
                .andExpect(jsonPath("$[1].name").value("Майже 1000"));
    }

    @Test
    void countFunction_countsCategoryIgnoringCase() throws Exception {
        givenEquipment("Ремінь 1", "Ремені");
        givenEquipment("Ремінь 2", "Ремені");
        givenEquipment("Стіл", "Столи");

        mockMvc.perform(get("/api/equipment/count").param("category", "ремені"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("ремені"))
                .andExpect(jsonPath("$.count").value(2));
    }

    // ---------------- ПЗ 2.5: повнотекстовий пошук ----------------

    @Test
    void search_findsByWord_throughAllLayers_rankedByRelevance() throws Exception {
        givenEquipment("Стіл", "Столи");
        givenEquipment("Ремінь для тяги", "Ремені");
        givenEquipment("Ремінь ремінь подвійний", "Ремені");

        mockMvc.perform(get("/api/equipment/search").param("q", "ремінь"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ремінь ремінь подвійний"));   // вищий ts_rank
    }

    @Test
    void search_emptyQuery_returnsEmptyList() throws Exception {
        givenEquipment("Стіл", "Столи");

        mockMvc.perform(get("/api/equipment/search").param("q", "  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
