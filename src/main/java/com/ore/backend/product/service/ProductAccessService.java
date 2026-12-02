package com.ore.backend.product.service;

import com.ore.backend.family.repository.FamilyMembershipRepository;
import com.ore.backend.global.exception.CustomException;
import com.ore.backend.global.exception.ErrorCode;
import com.ore.backend.product.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductAccessService {

    private final FamilyMembershipRepository familyMembershipRepository;

    public void validateReadAccess(UUID userId, ProductEntity product) {
        if (!hasReadAccess(userId, product)) {
            throw new CustomException(ErrorCode.PRODUCT_NOT_FOUND);
        }
    }

    public void validateReadAccessOrForbidden(UUID userId, ProductEntity product) {
        if (!hasReadAccess(userId, product)) {
            throw new CustomException(ErrorCode.FORBIDDEN_PRODUCT_ACCESS);
        }
    }

    private boolean hasReadAccess(UUID userId, ProductEntity product) {
        boolean isOwner = product.getUser().getUserId().equals(userId);

        return isOwner || familyMembershipRepository.existsActiveRelationshipBetween(
                userId,
                product.getUser().getUserId()
        );
    }
}
