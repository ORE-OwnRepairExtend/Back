package com.ore.backend.product.event;

import java.util.UUID;

public record ProductCreatedEvent(UUID productId) {
}
