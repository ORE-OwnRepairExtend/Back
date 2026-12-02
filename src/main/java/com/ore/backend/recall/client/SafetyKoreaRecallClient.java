package com.ore.backend.recall.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SafetyKoreaRecallClient {

    private static final String SUCCESS_CODE = "2000";

    private final RestClient.Builder restClientBuilder;

    @Value("${safety-korea.auth-key}")
    private String authKey;

    public boolean isConfigured() {
        return authKey != null && !authKey.isBlank();
    }

    public List<SafetyKoreaRecallResponse.RecallItem> searchByModelName(String modelName) {
        if (!isConfigured()) {
            return List.of();
        }

        try {
            SafetyKoreaRecallResponse response = restClientBuilder
                    .baseUrl("https://www.safetykorea.kr")
                    .build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/openapi/api/recall/recallList.json")
                            .queryParam("conditionKey", "recallModelName")
                            .queryParam("conditionValue", modelName)
                            .build())
                    .header("AuthKey", authKey)
                    .retrieve()
                    .body(SafetyKoreaRecallResponse.class);

            return isSuccessful(response) && response.getResultData() != null
                    ? response.getResultData()
                    : List.of();
        } catch (Exception ignored) {
            return List.of();
        }
    }

    public SafetyKoreaRecallResponse.RecallItem getDetail(String recallUid) {
        if (!isConfigured()) {
            return null;
        }

        try {
            SafetyKoreaRecallDetailResponse response = restClientBuilder
                    .baseUrl("https://www.safetykorea.kr")
                    .build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/openapi/api/recall/recallDetail.json")
                            .queryParam("recallUid", recallUid)
                            .build())
                    .header("AuthKey", authKey)
                    .retrieve()
                    .body(SafetyKoreaRecallDetailResponse.class);

            return isSuccessful(response) && response.getResultData() != null
                    ? response.getResultData()
                    : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean isSuccessful(SafetyKoreaRecallResponse response) {
        return response != null && SUCCESS_CODE.equals(response.getResultCode());
    }

    private boolean isSuccessful(SafetyKoreaRecallDetailResponse response) {
        return response != null && SUCCESS_CODE.equals(response.getResultCode());
    }
}
