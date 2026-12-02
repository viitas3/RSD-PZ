package com.ua.armstore.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Одиниця спорядження для армреслінгу (стіл, рукоятка, ремінь, фіксатор тощо).
 *
 * ПЗ 2.3: клас став JPA-сутністю (@Entity) — Hibernate зберігає його в таблиці equipment.
 * Поля, гетери й сетери (доменний контракт) НЕ змінилися, тож сервіс і контролер працюють як раніше.
 * Таблицю створює Liquibase (001-create-equipment.yaml); Hibernate лише перевіряє її (validate).
 */
@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // id генерує БД (IDENTITY-колонка)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private BigDecimal price;

    private String category;      // Столи, Рукоятки, Ремені, Фіксатори...

    private String material;

    private Double weightKg;      // колонка weight_kg

    private String imageUrl;      // колонка image_url — фото для картки

    @Column(length = 2000)
    private String description;   // опис для сторінки товару

    private String hand;          // для якої руки: Права / Ліва / Обидві

    /** Порожній конструктор обов'язковий для JPA. */
    public Equipment() {
    }

    public Equipment(Long id, String name, String brand, BigDecimal price, String category,
                     String material, Double weightKg, String imageUrl, String description,
                     String hand) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.category = category;
        this.material = material;
        this.weightKg = weightKg;
        this.imageUrl = imageUrl;
        this.description = description;
        this.hand = hand;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getHand() { return hand; }
    public void setHand(String hand) { this.hand = hand; }
}
