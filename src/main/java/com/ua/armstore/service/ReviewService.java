package com.ua.armstore.service;

import com.ua.armstore.web.dto.ReplyRequest;
import com.ua.armstore.web.dto.ReviewDto;
import com.ua.armstore.web.dto.ReviewRequest;

import java.util.List;

/** ПЗ 2.6: відгуки на спорядження (MongoDB). */
public interface ReviewService {
    /** Відгуки спорядження, найновіші спершу; 404, якщо спорядження немає в PostgreSQL. */
    List<ReviewDto> findForEquipment(Long equipmentId);

    /** Додати відгук; 404, якщо спорядження немає в PostgreSQL. */
    ReviewDto add(Long equipmentId, ReviewRequest request);

    /** Додати вкладену відповідь до відгуку; 404, якщо відгуку немає. */
    ReviewDto addReply(String reviewId, ReplyRequest request);

    /** Відгуки, де є відповідь цього автора (запит за вкладеним полем replies.author). */
    List<ReviewDto> findByReplyAuthor(String author);

    /** Видалити відгук; 404, якщо його немає. */
    void delete(String reviewId);
}
