package com.ua.armstore.service;

import com.ua.armstore.domain.Review;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.exception.ReviewNotFoundException;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.repository.mongo.ReviewRepository;
import com.ua.armstore.web.dto.ReplyRequest;
import com.ua.armstore.web.dto.ReviewDto;
import com.ua.armstore.web.dto.ReviewRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * ПЗ 2.6: POLYGLOT PERSISTENCE — спорядження в PostgreSQL, відгуки в MongoDB.
 *
 * Між сховищами немає зовнішнього ключа, тому узгодженість гарантує КОД: перед додаванням
 * відгуку перевіряємо, що спорядження з таким id існує в PostgreSQL (інакше 404).
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviews;
    private final EquipmentRepository equipment;

    public ReviewServiceImpl(ReviewRepository reviews, EquipmentRepository equipment) {
        this.reviews = reviews;
        this.equipment = equipment;
    }

    @Override
    public List<ReviewDto> findForEquipment(Long equipmentId) {
        requireEquipment(equipmentId);
        return reviews.findByEquipmentIdOrderByCreatedAtDesc(equipmentId).stream()
                .map(ReviewServiceImpl::toDto)
                .toList();
    }

    @Override
    public ReviewDto add(Long equipmentId, ReviewRequest request) {
        requireEquipment(equipmentId);
        Review review = new Review(null, equipmentId, request.author(), request.rating(),
                request.text(), request.usedFor(), Instant.now());
        return toDto(reviews.save(review));   // _id генерує MongoDB
    }

    @Override
    public ReviewDto addReply(String reviewId, ReplyRequest request) {
        Review review = reviews.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        review.getReplies().add(new Review.Reply(request.author(), request.text(), Instant.now()));
        return toDto(reviews.save(review));   // увесь документ (з вкладеними відповідями) — одним записом
    }

    @Override
    public List<ReviewDto> findByReplyAuthor(String author) {
        return reviews.findByRepliesAuthorOrderByCreatedAtDesc(author).stream()
                .map(ReviewServiceImpl::toDto)
                .toList();
    }

    @Override
    public void delete(String reviewId) {
        if (!reviews.existsById(reviewId)) {
            throw new ReviewNotFoundException(reviewId);
        }
        reviews.deleteById(reviewId);
    }

    private void requireEquipment(Long equipmentId) {
        if (equipment.findById(equipmentId).isEmpty()) {
            throw new EquipmentNotFoundException(equipmentId);
        }
    }

    private static ReviewDto toDto(Review r) {
        List<ReviewDto.ReplyDto> replies = r.getReplies() == null ? List.of()
                : r.getReplies().stream()
                        .map(x -> new ReviewDto.ReplyDto(x.getAuthor(), x.getText(), x.getCreatedAt()))
                        .toList();
        return new ReviewDto(r.getId(), r.getEquipmentId(), r.getAuthor(), r.getRating(), r.getText(),
                r.getUsedFor(), r.getCreatedAt(), replies);
    }
}
