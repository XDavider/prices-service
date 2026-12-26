package com.eecommerce.prices_service.repository;

import com.eecommerce.prices_service.model.Price;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PriceRepository extends JpaRepository<Price, Long> {

        @Query("""
                        SELECT p FROM Price p
                        WHERE p.productId = :productId
                          AND p.brandId = :brandId
                          AND p.startDate <= :applicationDate
                          AND p.endDate >= :applicationDate
                        ORDER BY p.priority DESC
                        LIMIT 1
                        """)
        Optional<Price> findTopApplicablePrice(
                        @Param("productId") Long productId,
                        @Param("brandId") Long brandId,
                        @Param("applicationDate") LocalDateTime applicationDate);
}