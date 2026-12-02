package com.ore.backend.recall.service;

import com.ore.backend.product.event.ProductCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ProductRecallEventListener {

    private final RecallSyncService recallSyncService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void syncRecallAfterProductCreated(ProductCreatedEvent event) {
        recallSyncService.syncProduct(event.productId());
    }
}
