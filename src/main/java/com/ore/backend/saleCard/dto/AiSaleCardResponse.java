package com.ore.backend.saleCard.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AiSaleCardResponse {

    private Integer score;
    private String analysis;
}
