package com.ore.backend.notification.dto;

import com.ore.backend.notification.entity.NotificationEntity;
import com.ore.backend.notification.entity.NotificationStatus;
import com.ore.backend.notification.entity.NotificationType;
import com.ore.backend.family.entity.FamilyInvitationStatus;
import com.ore.backend.ownershipTransfer.entity.OwnershipTransferStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class GetNotificationResponse {

    private UUID notificationId;

    private UUID productId;

    private String productName;

    private String productNickname;

    private UUID reminderId;

    private NotificationType notificationType;

    private Boolean isFamilyRecall;

    private String ownerName;

    private NotificationStatus status;

    private FamilyInvitationStatus invitationStatus;

    private OwnershipTransferStatus ownershipTransferStatus;

    private String message;

    private Boolean isRead;

    private String referenceType;

    private UUID referenceId;

    private LocalDateTime createdAt;

    public static GetNotificationResponse from(NotificationEntity notification, UUID currentUserId) {
        boolean isRecall = notification.getNotificationType() == NotificationType.RECALL
                && notification.getProduct() != null;

        return GetNotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .productId(notification.getProduct() == null
                        ? null
                        : notification.getProduct().getProductId())
                .productName(notification.getProduct() == null
                        ? null
                        : notification.getProduct().getName())
                .productNickname(notification.getProduct() == null
                        ? null
                        : notification.getProduct().getNickname())
                .reminderId(notification.getReminder() == null
                        ? null
                        : notification.getReminder().getReminderId())
                .notificationType(notification.getNotificationType())
                .isFamilyRecall(isRecall
                        ? !notification.getProduct().getUser().getUserId().equals(currentUserId)
                        : null)
                .ownerName(isRecall
                        ? notification.getProduct().getUser().getName()
                        : null)
                .status(notification.getStatus())
                .invitationStatus(notification.getInvitationStatus())
                .ownershipTransferStatus(notification.getOwnershipTransferStatus())
                .message(notification.getMessage())
                .isRead(notification.getIsRead())
                .referenceType(notification.getReferenceType())
                .referenceId(notification.getReferenceId())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
