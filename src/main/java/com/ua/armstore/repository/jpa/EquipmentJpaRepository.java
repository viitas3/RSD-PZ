package com.ua.armstore.repository.jpa;

import com.ua.armstore.domain.Equipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data репозиторій: реалізацію (save, findById, findAll(Pageable), deleteById...)
 * Spring генерує сам під час запуску.
 */
public interface EquipmentJpaRepository extends JpaRepository<Equipment, Long> {

    /** ПОХІДНИЙ метод (derived query): SQL будується з назви методу — SELECT ... ORDER BY id ASC. */
    List<Equipment> findAllByOrderByIdAsc();

    /**
     * JPQL (@Query): запит до СУТНОСТІ Equipment, а не до таблиці.
     * (:x IS NULL OR ...) робить кожен фільтр необов'язковим. Значення приходять уже в нижньому
     * регістрі; CAST(... AS string) потрібен, щоб PostgreSQL знав тип параметра, коли він null.
     */
    @Query("""
            SELECT e FROM Equipment e
            WHERE (:category IS NULL OR LOWER(e.category) = CAST(:category AS string))
              AND (:hand IS NULL OR LOWER(e.hand) = CAST(:hand AS string))
            ORDER BY e.id
            """)
    List<Equipment> findByFilters(@Param("category") String category, @Param("hand") String hand);

    /**
     * Те саме з пагінацією: повертає Page — окрім вмісту сторінки Spring виконує countQuery,
     * щоб знати totalElements / totalPages. Сортування (ORDER BY) Spring додає з Pageable.
     */
    @Query(value = """
            SELECT e FROM Equipment e
            WHERE (:category IS NULL OR LOWER(e.category) = CAST(:category AS string))
              AND (:hand IS NULL OR LOWER(e.hand) = CAST(:hand AS string))
            """,
            countQuery = """
            SELECT count(e) FROM Equipment e
            WHERE (:category IS NULL OR LOWER(e.category) = CAST(:category AS string))
              AND (:hand IS NULL OR LOWER(e.hand) = CAST(:hand AS string))
            """)
    Page<Equipment> findPage(@Param("category") String category, @Param("hand") String hand,
                             Pageable pageable);

    /**
     * ПЗ 2.5: ПОВНОТЕКСТОВИЙ ПОШУК — лише нативним SQL (у JPQL немає операторів FTS).
     * plainto_tsquery — сирий текст -> tsquery (слова через логічне «І»: кілька слів звужують результат);
     * @@ — чи відповідає документ (tsvector) запиту; ts_rank — оцінка релевантності для сортування.
     * Шукає за СЛОВОМ, а не підрядком (на відміну від LIKE) і використовує GIN-індекс.
     */
    @Query(value = """
            SELECT * FROM equipment
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Equipment> searchFullText(@Param("q") String q);

    /** НАТИВНИЙ SQL: читаємо VIEW як звичайну таблицю (view містить усі колонки equipment). */
    @Query(value = "SELECT * FROM equipment_budget ORDER BY price", nativeQuery = true)
    List<Equipment> findBudgetView();

    /** НАТИВНИЙ SQL: виклик збереженої функції PostgreSQL. */
    @Query(value = "SELECT count_equipment_by_category(:category)", nativeQuery = true)
    long countByCategoryFunction(@Param("category") String category);
}
