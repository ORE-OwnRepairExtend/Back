package com.ore.backend.recall.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@Slf4j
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

            if (!isSuccessful(response)) {
                log.warn(
                        "제품안전정보센터 리콜 목록 조회 실패: modelNumber={}, resultCode={}, resultMessage={}",
                        modelName,
                        response == null ? null : response.getResultCode(),
                        response == null ? null : response.getResultMsg()
                );
                return List.of();
            }

            return response.getResultData() != null ? response.getResultData() : List.of();
        } catch (Exception exception) {
            log.warn("제품안전정보센터 리콜 목록 호출 중 예외 발생: modelNumber={}", modelName, exception);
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

            if (!isSuccessful(response)) {
                log.warn(
                        "제품안전정보센터 리콜 상세 조회 실패: recallUid={}, resultCode={}, resultMessage={}",
                        recallUid,
                        response == null ? null : response.getResultCode(),
                        response == null ? null : response.getResultMsg()
                );
                return null;
            }

            return response.getResultData();
        } catch (Exception exception) {
            log.warn("제품안전정보센터 리콜 상세 호출 중 예외 발생: recallUid={}", recallUid, exception);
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
