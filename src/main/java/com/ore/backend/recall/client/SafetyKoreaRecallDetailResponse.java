package com.ore.backend.recall.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SafetyKoreaRecallDetailResponse {

    private String resultCode;
    private String resultMsg;
    private SafetyKoreaRecallResponse.RecallItem resultData;
}
