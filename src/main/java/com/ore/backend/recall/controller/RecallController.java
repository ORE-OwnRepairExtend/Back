package com.ore.backend.recall.controller;

import com.ore.backend.recall.dto.GetRecallDetailResponse;
import com.ore.backend.recall.service.RecallService;
import com.ore.backend.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products/{productId}/recalls")
public class RecallController {

    private final RecallService recallService;
    private final JwtProvider jwtProvider;

    @GetMapping("/{recallId}")
    public ResponseEntity<GetRecallDetailResponse> getRecallDetail(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable UUID productId,
            @PathVariable UUID recallId
    ) {
        String accessToken = authorizationHeader.replace("Bearer ", "");
        UUID userId = jwtProvider.getUserId(accessToken);

        return ResponseEntity.ok(recallService.getRecallDetail(userId, productId, recallId));
    }
}
