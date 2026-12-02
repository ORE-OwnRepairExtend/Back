package com.ore.backend.recall.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "recall_images")
public class RecallImageEntity {

    @Id
    @GeneratedValue
    @Column(name = "recall_image_id", nullable = false, updatable = false)
    private UUID recallImageId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recall_id", nullable = false)
    private RecallEntity recall;

    @Column(name = "image_type", length = 50)
    private String imageType;

    @Column(name = "image_url", nullable = false, length = 1000)
    private String imageUrl;

    @Builder
    public RecallImageEntity(RecallEntity recall, String imageType, String imageUrl) {
        this.recall = recall;
        this.imageType = imageType;
        this.imageUrl = imageUrl;
    }
}
