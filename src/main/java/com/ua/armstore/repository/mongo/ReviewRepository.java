package com.ua.armstore.repository.mongo;

import com.ua.armstore.domain.Review;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * ПЗ 2.6: MongoRepository дає готовий CRUD (save, findById, findAll, deleteById, count...),
 * реалізацію генерує Spring Data MongoDB. Тип ключа — String, бо _id у Mongo — рядок (ObjectId).
 */
public interface ReviewRepository extends MongoRepository<Review, String> {

    /** ПОХІДНИЙ метод: відгуки одного спорядження, найновіші спершу. */
    List<Review> findByEquipmentIdOrderByCreatedAtDesc(Long equipmentId);

    /** ПОХІДНИЙ метод за ВКЛАДЕНИМ полем: відгуки, де є відповідь цього автора (replies.author). */
    List<Review> findByRepliesAuthorOrderByCreatedAtDesc(String author);

    /** ПОХІДНИЙ метод: кількість відгуків спорядження. */
    long countByEquipmentId(Long equipmentId);
}
