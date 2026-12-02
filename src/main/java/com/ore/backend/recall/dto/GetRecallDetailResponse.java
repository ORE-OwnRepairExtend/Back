package com.ore.backend.recall.dto;

import com.ore.backend.recall.entity.RecallImageEntity;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GetRecallDetailResponse {

    private String productNickname;
    private String productImageUrl;
    private String modelName;
    private String hazardInfo;
    private String actionGuide;
    private List<RecallImage> recallImages;
    private String recallDetailUrl;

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
