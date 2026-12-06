package com.ore.backend.saleCard.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class AiSaleCardRequest {

    private Product product;
    private ManagementInfo managementInfo;

    @Getter
    @Builder
    public static class Product {
        private UUID productId;
        private String name;
        private String nickname;
        private String category;
    }

    @Getter
    @Builder
    public static class ManagementInfo {
        private LocalDate purchaseDate;
        private Long usageDays;
        private Integer warrantyMonths;
        private LocalDate warrantyEndDate;
        private String warrantyStatus;
        private long repairCount;
        private boolean hasRecall;
        private boolean hasOwnershipTransfer;
    }
}
