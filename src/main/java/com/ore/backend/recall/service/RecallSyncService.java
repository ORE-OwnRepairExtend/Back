package com.ore.backend.recall.service;

import com.ore.backend.notification.service.NotificationCreateService;
import com.ore.backend.product.entity.ProductEntity;
import com.ore.backend.product.repository.ProductRepository;
import com.ore.backend.productModel.entity.ProductModelEntity;
import com.ore.backend.productModel.repository.ProductModelRepository;
import com.ore.backend.productSource.entity.ProductSourceEntity;
import com.ore.backend.recall.client.SafetyKoreaRecallClient;
import com.ore.backend.recall.client.SafetyKoreaRecallResponse;
import com.ore.backend.recall.entity.ProductRecallEntity;
import com.ore.backend.recall.entity.RecallEntity;
import com.ore.backend.recall.entity.RecallImageEntity;
import com.ore.backend.recall.repository.ProductRecallRepository;
import com.ore.backend.recall.repository.RecallImageRepository;
import com.ore.backend.recall.repository.RecallRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecallSyncService {

    private final ProductRepository productRepository;
    private final ProductModelRepository productModelRepository;
    private final RecallRepository recallRepository;
    private final RecallImageRepository recallImageRepository;
    private final ProductRecallRepository productRecallRepository;
    private final SafetyKoreaRecallClient safetyKoreaRecallClient;
    private final NotificationCreateService notificationCreateService;

    @Transactional
    public void syncAllProducts() {
        if (!safetyKoreaRecallClient.isConfigured()) {
            return;
        }

        productRepository.findAllWithRecallDetails()
                .forEach(product -> sync(product));
    }

    @Transactional
    public void syncProduct(UUID productId) {
        if (!safetyKoreaRecallClient.isConfigured()) {
            return;
        }

        productRepository.findWithDetailsByProductId(productId)
                .ifPresent(this::sync);
    }

    private void sync(ProductEntity product) {
        ProductModelEntity model = resolveProductModel(product);

        if (model == null || model.getModelNumber() == null || model.getModelNumber().isBlank()) {
            return;
        }

        safetyKoreaRecallClient.searchByModelName(model.getModelNumber()).stream()
                .filter(recall -> isMatchingRecall(model, recall))
                .forEach(recall -> saveProductRecall(product, recall));
    }

    private ProductModelEntity resolveProductModel(ProductEntity product) {
        if (product.getModel() != null) {
            return product.getModel();
        }

        ProductSourceEntity source = product.getSource();
        if (source == null || source.getModelNumber() == null || source.getModelNumber().isBlank()) {
            return null;
        }

        ProductModelEntity model = productModelRepository.findByModelNumber(source.getModelNumber())
                .orElseGet(() -> productModelRepository.save(ProductModelEntity.builder()
                        .brandName(source.getBrandName())
                        .modelNumber(source.getModelNumber())
                        .build()));
        product.connectModel(model);
        return model;
    }

    private boolean isMatchingRecall(
            ProductModelEntity model,
            SafetyKoreaRecallResponse.RecallItem recall
    ) {
        boolean modelMatches = recall.getRecallModelName() != null
                && java.util.Arrays.stream(recall.getRecallModelName().split(","))
                .map(this::normalize)
                .anyMatch(normalize(model.getModelNumber())::equals);

        if (!modelMatches) {
            return false;
        }

        return model.getBrandName() == null || model.getBrandName().isBlank()
                || recall.getRecallBrandName() == null || recall.getRecallBrandName().isBlank()
                || normalize(model.getBrandName()).equals(normalize(recall.getRecallBrandName()));
    }

    private void saveProductRecall(ProductEntity product, SafetyKoreaRecallResponse.RecallItem listItem) {
        SafetyKoreaRecallResponse.RecallItem detailItem = safetyKoreaRecallClient.getDetail(listItem.getRecallUid());
        SafetyKoreaRecallResponse.RecallItem recallItem = detailItem == null ? listItem : detailItem;

        RecallEntity recall = recallRepository.findBySafetyKoreaRecallUid(recallItem.getRecallUid())
                .map(existingRecall -> {
                    existingRecall.update(
                            recallItem.getRecallModelName(),
                            recallItem.getRecallBrandName(),
                            recallItem.getHarmDscr(),
                            recallItem.getPublishActionDscr()
                    );
                    return existingRecall;
                })
                .orElseGet(() -> recallRepository.save(RecallEntity.builder()
                        .safetyKoreaRecallUid(recallItem.getRecallUid())
                        .modelName(recallItem.getRecallModelName())
                        .brandName(recallItem.getRecallBrandName())
                        .hazardInfo(recallItem.getHarmDscr())
                        .actionGuide(recallItem.getPublishActionDscr())
                        .build()));

        if (detailItem != null) {
            replaceImages(recall, detailItem.getRecallFiles());
        }

        if (productRecallRepository.existsByProduct_ProductIdAndRecall_RecallId(
                product.getProductId(), recall.getRecallId()
        )) {
            return;
        }

        ProductRecallEntity productRecall = productRecallRepository.save(ProductRecallEntity.builder()
                .product(product)
                .recall(recall)
                .build());

        notificationCreateService.createRecallNotifications(productRecall);
    }

    private void replaceImages(
            RecallEntity recall,
            List<SafetyKoreaRecallResponse.RecallFile> recallFiles
    ) {
        recallImageRepository.deleteByRecall_RecallId(recall.getRecallId());

        if (recallFiles == null) {
            return;
        }

        recallImageRepository.saveAll(recallFiles.stream()
                .filter(file -> file.getImageUrl() != null && !file.getImageUrl().isBlank())
                .map(file -> RecallImageEntity.builder()
                        .recall(recall)
                        .imageType(file.getFileDiv())
                        .imageUrl(file.getImageUrl())
                        .build())
                .toList());
    }

    private String normalize(String value) {
        return value == null
                ? ""
                : value.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9가-힣]", "");
    }
}
