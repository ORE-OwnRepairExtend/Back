package com.ore.backend.recall.repository;

import com.ore.backend.recall.entity.RecallEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RecallRepository extends JpaRepository<RecallEntity, UUID> {

    Optional<RecallEntity> findBySafetyKoreaRecallUid(String safetyKoreaRecallUid);
}
