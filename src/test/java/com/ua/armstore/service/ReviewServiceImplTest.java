package com.ua.armstore.service;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.domain.Review;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.exception.ReviewNotFoundException;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.repository.mongo.ReviewRepository;
import com.ua.armstore.web.dto.ReplyRequest;
import com.ua.armstore.web.dto.ReviewDto;
import com.ua.armstore.web.dto.ReviewRequest;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** ПЗ 2.6: модульний тест сервісу відгуків — обидва репозиторії замоковано. */
class ReviewServiceImplTest {

    private final ReviewRepository reviews = mock(ReviewRepository.class);
    private final EquipmentRepository equipment = mock(EquipmentRepository.class);
    private final ReviewService service = new ReviewServiceImpl(reviews, equipment);

    @Test
    void add_checksEquipmentExistsInPostgres_beforeSavingToMongo() {
        when(equipment.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.add(7L, new ReviewRequest("Іван", 5, "Текст", null)))
                .isInstanceOf(EquipmentNotFoundException.class);
        verify(reviews, never()).save(any());
    }

    @Test
    void add_savesWithEquipmentIdAndCreatedAt() {
        when(equipment.findById(7L)).thenReturn(Optional.of(new Equipment()));
        when(reviews.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId("abc");
            return r;
        });

        ReviewDto dto = service.add(7L, new ReviewRequest("Іван", 5, "Текст", "змагання"));

        assertThat(dto.id()).isEqualTo("abc");
        assertThat(dto.equipmentId()).isEqualTo(7L);
        assertThat(dto.createdAt()).isNotNull();
        assertThat(dto.replies()).isEmpty();
    }

    @Test
    void addReply_appendsNestedReply() {
        Review review = new Review("r1", 7L, "Іван", 4, "Питання", null, Instant.now());
        when(reviews.findById("r1")).thenReturn(Optional.of(review));
        when(reviews.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewDto dto = service.addReply("r1", new ReplyRequest("Магазин", "Відповідь"));

        assertThat(dto.replies()).extracting(ReviewDto.ReplyDto::author).containsExactly("Магазин");
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(reviews.existsById("nope")).thenReturn(false);

        assertThatThrownBy(() -> service.delete("nope")).isInstanceOf(ReviewNotFoundException.class);
        verify(reviews, never()).deleteById(any());
    }
}
