package com.ore.backend.recall.service;

import com.ore.backend.global.exception.CustomException;
import com.ore.backend.global.exception.ErrorCode;
import com.ore.backend.global.s3.S3ImageStorageService;
import com.ore.backend.product.entity.ProductEntity;
import com.ore.backend.product.repository.ProductRepository;
import com.ore.backend.product.service.ProductAccessService;
import com.ore.backend.productImage.repository.ProductImageRepository;
import com.ore.backend.recall.dto.GetRecallDetailResponse;
import com.ore.backend.recall.entity.ProductRecallEntity;
import com.ore.backend.recall.repository.ProductRecallRepository;
import com.ore.backend.recall.repository.RecallImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecallService {

    private static final String DETAIL_URL_PREFIX =
            "https://www.safetykorea.kr/recall/ajax/recallBoard?recallUid=";

    private final ProductRepository productRepository;
    private final ProductRecallRepository productRecallRepository;
    private final RecallImageRepository recallImageRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductAccessService productAccessService;
    private final S3ImageStorageService s3ImageStorageService;

    public GetRecallDetailResponse getRecallDetail(UUID userId, UUID productId, UUID recallId) {
        ProductEntity product = productRepository.findWithDetailsByProductId(productId)
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));

        productAccessService.validateReadAccessOrForbidden(userId, product);

        ProductRecallEntity productRecall = productRecallRepository
                .findByProduct_ProductIdAndRecall_RecallId(productId, recallId)
                .orElseThrow(() -> new CustomException(ErrorCode.RECALL_NOT_FOUND));

        String productImageUrl = productImageRepository.findByProduct_ProductId(productId)
                .map(image -> s3ImageStorageService.generatePresignedUrl(image.getImageUrl()))
                .orElse(null);

        return GetRecallDetailResponse.builder()
                .productNickname(product.getNickname())
                .productImageUrl(productImageUrl)
                .modelName(productRecall.getRecall().getModelName())
                .hazardInfo(productRecall.getRecall().getHazardInfo())
                .actionGuide(productRecall.getRecall().getActionGuide())
                .recallImages(recallImageRepository
                        .findByRecall_RecallIdOrderByRecallImageIdAsc(recallId)
                        .stream()
                        .map(GetRecallDetailResponse.RecallImage::from)
                        .toList())
                .recallDetailUrl(DETAIL_URL_PREFIX + productRecall.getRecall().getSafetyKoreaRecallUid())
                .build();
    }
}
