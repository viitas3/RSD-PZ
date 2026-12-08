package com.ua.armstore.web;

import com.ua.armstore.service.ReviewService;
import com.ua.armstore.web.dto.ReplyRequest;
import com.ua.armstore.web.dto.ReviewDto;
import com.ua.armstore.web.dto.ReviewRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** ПЗ 2.6: відгуки — під-ресурс спорядження (дані в MongoDB). */
@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** Відгуки спорядження, найновіші спершу (404, якщо спорядження немає). */
    @GetMapping("/api/equipment/{equipmentId}/reviews")
    public List<ReviewDto> list(@PathVariable Long equipmentId) {
        return reviewService.findForEquipment(equipmentId);
    }

    /** Додати відгук: 201; 404 — спорядження немає; 400 — невалідні дані. */
    @PostMapping("/api/equipment/{equipmentId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto add(@PathVariable Long equipmentId, @Valid @RequestBody ReviewRequest request) {
        return reviewService.add(equipmentId, request);
    }

    /** Додати вкладену відповідь до відгуку: 201; 404 — відгуку немає. */
    @PostMapping("/api/reviews/{reviewId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto reply(@PathVariable String reviewId, @Valid @RequestBody ReplyRequest request) {
        return reviewService.addReply(reviewId, request);
    }

    /** Пошук за вкладеним полем: відгуки, де відповідав цей автор. */
    @GetMapping("/api/reviews")
    public List<ReviewDto> byReplyAuthor(@RequestParam String replyAuthor) {
        return reviewService.findByReplyAuthor(replyAuthor);
    }

    /** Видалити відгук: 204; 404 — відгуку немає. */
    @DeleteMapping("/api/reviews/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ResponseEntity.noContent().build();
    }
}
