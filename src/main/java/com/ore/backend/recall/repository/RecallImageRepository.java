package com.ore.backend.recall.repository;

import com.ore.backend.recall.entity.RecallImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RecallImageRepository extends JpaRepository<RecallImageEntity, UUID> {

    List<RecallImageEntity> findByRecall_RecallIdOrderByRecallImageIdAsc(UUID recallId);

    void deleteByRecall_RecallId(UUID recallId);
}
