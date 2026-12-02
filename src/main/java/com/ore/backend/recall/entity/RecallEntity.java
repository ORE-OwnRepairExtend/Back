package com.ore.backend.recall.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "recalls", uniqueConstraints = {
        @UniqueConstraint(name = "uk_recalls_safety_korea_uid", columnNames = "safety_korea_recall_uid")
})
public class RecallEntity {

    @Id
    @GeneratedValue
    @Column(name = "recall_id", nullable = false, updatable = false)
    private UUID recallId;

    @Column(name = "safety_korea_recall_uid", nullable = false, length = 50)
    private String safetyKoreaRecallUid;

    @Column(name = "model_name", length = 500)
    private String modelName;

    @Column(name = "brand_name", length = 200)
    private String brandName;

    @Column(name = "hazard_info", columnDefinition = "text")
    private String hazardInfo;

    @Column(name = "action_guide", columnDefinition = "text")
    private String actionGuide;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Builder
    public RecallEntity(
            String safetyKoreaRecallUid,
            String modelName,
            String brandName,
            String hazardInfo,
            String actionGuide
    ) {
        this.safetyKoreaRecallUid = safetyKoreaRecallUid;
        this.modelName = modelName;
        this.brandName = brandName;
        this.hazardInfo = hazardInfo;
        this.actionGuide = actionGuide;
    }

    public void update(String modelName, String brandName, String hazardInfo, String actionGuide) {
        this.modelName = modelName;
        this.brandName = brandName;
        this.hazardInfo = hazardInfo;
        this.actionGuide = actionGuide;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
