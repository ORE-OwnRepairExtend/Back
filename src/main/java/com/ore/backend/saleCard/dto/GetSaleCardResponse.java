package com.ore.backend.saleCard.dto;

import com.ore.backend.product.entity.ProductCategory;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class GetSaleCardResponse {

    private UUID productId;
    private String productName;
    private String productNickname;
    private ProductCategory category;
    private String sellerName;
    private Integer score;
    private LocalDate purchaseDate;
    private Long usageDays;
    private LocalDate warrantyEndDate;
    private String warrantyStatus;
    private long repairCount;
    private boolean hasRecall;
    private boolean hasOwnershipTransfer;
    private String analysis;
    private LocalDateTime generatedAt;
}
