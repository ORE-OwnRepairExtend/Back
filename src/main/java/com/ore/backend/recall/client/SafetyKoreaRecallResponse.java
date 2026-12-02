package com.ore.backend.recall.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SafetyKoreaRecallResponse {

    private String resultCode;
    private String resultMsg;
    private List<RecallItem> resultData;

    @Getter
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RecallItem {
        private String recallUid;
        private String recallProductName;
        private String recallBrandName;
        private String recallModelName;
        private String harmDscr;
        private String publishActionDscr;
        private List<RecallFile> recallFiles;
    }

    @Getter
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RecallFile {
        private String fileDiv;
        private String imageUrl;
    }
}
