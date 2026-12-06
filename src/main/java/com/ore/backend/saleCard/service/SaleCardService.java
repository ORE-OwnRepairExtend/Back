package com.ore.backend.saleCard.service;

import com.ore.backend.global.ai.AiClient;
import com.ore.backend.global.exception.CustomException;
import com.ore.backend.global.exception.ErrorCode;
import com.ore.backend.ownershipTransfer.entity.OwnershipTransferStatus;
import com.ore.backend.ownershipTransfer.repository.OwnershipTransferRepository;
import com.ore.backend.product.dto.ProductWarrantyInfo;
import com.ore.backend.product.entity.ProductEntity;
import com.ore.backend.product.repository.ProductRepository;
import com.ore.backend.product.service.ProductWarrantyCalculator;
import com.ore.backend.recall.repository.ProductRecallRepository;
import com.ore.backend.repairHistory.repository.RepairHistoryRepository;
import com.ore.backend.saleCard.dto.AiSaleCardRequest;
import com.ore.backend.saleCard.dto.AiSaleCardResponse;
import com.ore.backend.saleCard.dto.GetSaleCardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleCardService {

    private final ProductRepository productRepository;
    private final RepairHistoryRepository repairHistoryRepository;
    private final ProductRecallRepository productRecallRepository;
    private final OwnershipTransferRepository ownershipTransferRepository;
    private final ProductWarrantyCalculator productWarrantyCalculator;
    private final AiClient aiClient;

    public GetSaleCardResponse generateSaleCard(UUID userId, UUID productId) {
        ProductEntity product = productRepository.findWithDetailsByProductId(productId)
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!product.getUser().getUserId().equals(userId)) {
            throw new CustomException(ErrorCode.FORBIDDEN_SALE_CARD);
        }

        SaleCardWarrantyInfo warrantyInfo = calculateWarrantyInfo(product);
        Long usageDays = calculateUsageDays(product.getPurchaseDate());
        long repairCount = repairHistoryRepository.countByProduct_ProductId(productId);
        boolean hasRecall = productRecallRepository.existsByProduct_ProductId(productId);
        boolean hasOwnershipTransfer = ownershipTransferRepository
                .existsByProduct_ProductIdAndStatus(productId, OwnershipTransferStatus.ACCEPTED);

        AiSaleCardResponse aiResponse = aiClient.generateSaleCard(AiSaleCardRequest.builder()
                .product(AiSaleCardRequest.Product.builder()
                        .productId(product.getProductId())
                        .name(product.getName())
                        .nickname(product.getNickname())
                        .category(product.getCategory().name())
                        .build())
                .managementInfo(AiSaleCardRequest.ManagementInfo.builder()
                        .purchaseDate(product.getPurchaseDate())
                        .usageDays(usageDays)
                        .warrantyMonths(product.getWarrantyMonth())
                        .warrantyEndDate(warrantyInfo.warrantyEndDate())
                        .warrantyStatus(warrantyInfo.warrantyStatus())
                        .repairCount(repairCount)
                        .hasRecall(hasRecall)
                        .hasOwnershipTransfer(hasOwnershipTransfer)
                        .build())
                .build());

        return GetSaleCardResponse.builder()
                .productId(product.getProductId())
                .productName(product.getName())
                .productNickname(product.getNickname())
                .category(product.getCategory())
                .sellerName(product.getUser().getName())
                .score(aiResponse.getScore())
                .purchaseDate(product.getPurchaseDate())
                .usageDays(usageDays)
                .warrantyEndDate(warrantyInfo.warrantyEndDate())
                .warrantyStatus(warrantyInfo.warrantyStatus())
                .repairCount(repairCount)
                .hasRecall(hasRecall)
                .hasOwnershipTransfer(hasOwnershipTransfer)
                .analysis(aiResponse.getAnalysis())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    private Long calculateUsageDays(LocalDate purchaseDate) {
        if (purchaseDate == null) {
            return null;
        }

        return Math.max(0, ChronoUnit.DAYS.between(purchaseDate, LocalDate.now()));
    }

    private SaleCardWarrantyInfo calculateWarrantyInfo(ProductEntity product) {
        if (!productWarrantyCalculator.canCalculate(product)) {
            return new SaleCardWarrantyInfo(null, "UNKNOWN");
        }

        ProductWarrantyInfo warrantyInfo = productWarrantyCalculator.calculate(product);
        String warrantyStatus = warrantyInfo.getRemainingDays() >= 0 ? "ACTIVE" : "EXPIRED";

        return new SaleCardWarrantyInfo(warrantyInfo.getWarrantyEndDate(), warrantyStatus);
    }

    private record SaleCardWarrantyInfo(LocalDate warrantyEndDate, String warrantyStatus) {
    }
}
