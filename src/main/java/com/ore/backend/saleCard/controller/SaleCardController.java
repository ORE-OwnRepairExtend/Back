package com.ore.backend.saleCard.controller;

import com.ore.backend.saleCard.dto.GetSaleCardResponse;
import com.ore.backend.saleCard.service.SaleCardService;
import com.ore.backend.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class SaleCardController {

    private final SaleCardService saleCardService;
    private final JwtProvider jwtProvider;

    @PostMapping("/{productId}/sale-card")
    public ResponseEntity<GetSaleCardResponse> generateSaleCard(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable UUID productId
    ) {
        String accessToken = authorizationHeader.replace("Bearer ", "");
        UUID userId = jwtProvider.getUserId(accessToken);

        return ResponseEntity.ok(saleCardService.generateSaleCard(userId, productId));
    }
}
