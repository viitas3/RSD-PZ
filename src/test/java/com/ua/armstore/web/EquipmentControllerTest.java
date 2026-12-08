package com.ua.armstore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.service.EquipmentService;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.CategoryCountDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import com.ua.armstore.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ІНТЕГРАЦІЙНИЙ тест-ЗРІЗ веб-шару: @WebMvcTest піднімає лише контролер
 * (+ GlobalExceptionHandler, бо він @ControllerAdvice). Сервіс навмисно замокано —
 * тут перевіряється HTTP: маршрути, коди відповіді, JSON, валідація, формат помилок.
 */
@WebMvcTest(EquipmentController.class)
class EquipmentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private EquipmentService equipmentService;

    private EquipmentDetailDto sampleDetail(Long id) {
        return new EquipmentDetailDto(id, "Стіл Pro Table", "IronGrip", new BigDecimal("18500.00"),
                "Столи", "Сталь", 55.0, "/images/pro-table.jpg", "Змагальний стіл", "Обидві");
    }

    private EquipmentRequest validRequest() {
        return new EquipmentRequest("Стіл Pro Table", "IronGrip", new BigDecimal("18500.00"),
                "Столи", "Сталь", 55.0, "/images/pro-table.jpg", "Змагальний стіл", "Обидві");
    }

    private String json(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    @Test
    void list_returns200AndCards() throws Exception {
        when(equipmentService.findAll(null, null)).thenReturn(List.of(
                new EquipmentCardDto(1L, "Стіл Pro Table", "IronGrip", new BigDecimal("18500.00"),
                        "/images/pro-table.jpg")));

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Стіл Pro Table"));
    }

    @Test
    void list_withCategory_passesFilterToService() throws Exception {
        when(equipmentService.findAll("Столи", null)).thenReturn(List.of());

        mockMvc.perform(get("/api/equipment").param("category", "Столи"))
                .andExpect(status().isOk());

        verify(equipmentService).findAll("Столи", null);
    }

    @Test
    void list_withCategoryAndHand_passesBothFilters() throws Exception {
        when(equipmentService.findAll("Ремені", "Права")).thenReturn(List.of());

        mockMvc.perform(get("/api/equipment").param("category", "Ремені").param("hand", "Права"))
                .andExpect(status().isOk());

        verify(equipmentService).findAll("Ремені", "Права");
    }

    @Test
    void getOne_returns200WithDetails() throws Exception {
        when(equipmentService.findById(1L)).thenReturn(sampleDetail(1L));

        mockMvc.perform(get("/api/equipment/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Столи"))
                .andExpect(jsonPath("$.weightKg").value(55.0))
                .andExpect(jsonPath("$.hand").value("Обидві"));
    }

    @Test
    void getOne_missing_returns404WithErrorBody() throws Exception {
        when(equipmentService.findById(999L)).thenThrow(new EquipmentNotFoundException(999L));

        mockMvc.perform(get("/api/equipment/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Спорядження з id=999 не знайдено"));
    }

    @Test
    void create_valid_returns201() throws Exception {
        when(equipmentService.create(any(EquipmentRequest.class))).thenReturn(sampleDetail(6L));

        mockMvc.perform(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
    }

    @Test
    void create_invalid_returns400WithDetails() throws Exception {
        EquipmentRequest invalid = new EquipmentRequest("", "", new BigDecimal("-5"), "",
                null, -1.0, null, null, null);

        mockMvc.perform(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(5));

        verify(equipmentService, never()).create(any());   // до сервісу невалідні дані не дійшли
    }

    @Test
    void update_existing_returns200() throws Exception {
        when(equipmentService.update(eq(1L), any(EquipmentRequest.class))).thenReturn(sampleDetail(1L));

        mockMvc.perform(put("/api/equipment/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_missing_returns404() throws Exception {
        when(equipmentService.update(eq(999L), any(EquipmentRequest.class)))
                .thenThrow(new EquipmentNotFoundException(999L));

        mockMvc.perform(put("/api/equipment/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(validRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void delete_existing_returns204() throws Exception {
        doNothing().when(equipmentService).delete(1L);

        mockMvc.perform(delete("/api/equipment/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new EquipmentNotFoundException(999L)).when(equipmentService).delete(999L);

        mockMvc.perform(delete("/api/equipment/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ---------------- ПЗ 2.3 ----------------

    @Test
    void page_buildsPageableFromQueryParams() throws Exception {
        when(equipmentService.findPage(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageDto<>(List.of(), 1, 5, 20, 4));

        mockMvc.perform(get("/api/equipment/page")
                        .param("page", "1").param("size", "5").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(20))
                .andExpect(jsonPath("$.totalPages").value(4));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(equipmentService).findPage(isNull(), isNull(), captor.capture());
        Pageable p = captor.getValue();
        assertThat(p.getPageNumber()).isEqualTo(1);
        assertThat(p.getPageSize()).isEqualTo(5);
        assertThat(p.getSort().getOrderFor("price").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void page_withoutParams_usesDefaults() throws Exception {
        when(equipmentService.findPage(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageDto<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/api/equipment/page")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(equipmentService).findPage(isNull(), isNull(), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(0);
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);              // @PageableDefault
        assertThat(captor.getValue().getSort().getOrderFor("id")).isNotNull();   // сортування за id
    }

    @Test
    void count_returnsCategoryAndCount() throws Exception {
        when(equipmentService.countByCategory("Столи")).thenReturn(new CategoryCountDto("Столи", 3));

        mockMvc.perform(get("/api/equipment/count").param("category", "Столи"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(3));
    }

    // ---------------- ПЗ 2.5 ----------------

    @Test
    void search_passesQueryToService() throws Exception {
        when(equipmentService.search("ремінь")).thenReturn(List.of(
                new EquipmentCardDto(9L, "Ремінь", "IronGrip", new BigDecimal("690.00"), "/i.jpg")));

        mockMvc.perform(get("/api/equipment/search").param("q", "ремінь"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9));
    }
}
