package com.ore.backend.recall.repository;

import com.ore.backend.recall.entity.ProductRecallEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRecallRepository extends JpaRepository<ProductRecallEntity, UUID> {

    boolean existsByProduct_ProductId(UUID productId);

    boolean existsByProduct_ProductIdAndRecall_RecallId(UUID productId, UUID recallId);

    @EntityGraph(attributePaths = {"product", "product.user", "recall"})
    Optional<ProductRecallEntity> findByProduct_ProductIdAndRecall_RecallId(UUID productId, UUID recallId);
}
