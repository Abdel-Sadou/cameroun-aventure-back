package com.camerounaventure.module.circuit.repository;

import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CircuitRepository extends JpaRepository<Circuit, String> {

    Optional<Circuit> findBySlug(String slug);
    Optional<Circuit> findByIdAndDeletedFalse(String id);

    @Query("SELECT c FROM Circuit c WHERE " +
           "c.deleted = false AND c.published = true AND " +
           "(:category IS NULL OR c.category = :category) AND " +
           "(:difficulty IS NULL OR c.difficulty = :difficulty) AND " +
           "(:region IS NULL OR LOWER(c.region) LIKE LOWER(CONCAT('%', :region, '%'))) AND " +
           "(:destinationId IS NULL OR c.destination.id = :destinationId) AND " +
           "(:minPrice IS NULL OR c.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR c.price <= :maxPrice) AND " +
           "(:minDays IS NULL OR c.daysCount >= :minDays) AND " +
           "(:maxDays IS NULL OR c.daysCount <= :maxDays) AND " +
           "(:search IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.shortDescription) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Circuit> search(
            @Param("category") CircuitCategory category,
            @Param("difficulty") Difficulty difficulty,
            @Param("region") String region,
            @Param("destinationId") String destinationId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minDays") Integer minDays,
            @Param("maxDays") Integer maxDays,
            @Param("search") String search,
            Pageable pageable);

    List<Circuit> findAllByFeaturedTrueAndPublishedTrue();

    Page<Circuit> findAllByDestinationIdAndDeletedFalse(String destinationId, Pageable pageable);

    long countByDestinationIdAndDeletedFalse(String destinationId);

    @Modifying
    @Query("UPDATE Circuit c SET c.viewCount = c.viewCount + 1 WHERE c.id = :id")
    void incrementViewCount(@Param("id") String id);
}
