package com.ore.backend.recall.dto;

import com.ore.backend.product.dto.GetProductResponse;
import com.ore.backend.recall.entity.RecallImageEntity;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class GetRecallDetailResponse {

    private UUID recallId;
    private UUID productId;
    private String productNickname;
    private String productImageUrl;
    private String modelName;
    private String hazardInfo;
    private String actionGuide;
    private List<RecallImage> recallImages;
    private String recallDetailUrl;
    private GetProductResponse.Owner owner;

    @Getter
    @Builder
    public static class RecallImage {
        private String type;
        private String imageUrl;

        public static RecallImage from(RecallImageEntity image) {
            return RecallImage.builder()
                    .type(image.getImageType())
                    .imageUrl(image.getImageUrl())
                    .build();
        }
    }
}
