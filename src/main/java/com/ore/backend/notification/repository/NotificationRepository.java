package com.ore.backend.notification.repository;

import com.ore.backend.notification.entity.NotificationEntity;
import com.ore.backend.notification.entity.NotificationStatus;
import com.ore.backend.notification.entity.NotificationType;
import com.ore.backend.notification.entity.ReminderNotificationStage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {

    @EntityGraph(attributePaths = {"product", "product.user", "reminder"})
    List<NotificationEntity> findByUser_UserIdOrderByCreatedAtDesc(UUID userId);

    boolean existsByProduct_ProductIdAndNotificationTypeAndStatus(
            UUID productId,
            NotificationType notificationType,
            NotificationStatus status
    );

    boolean existsByReminder_ReminderIdAndNotificationTypeAndReminderStage(
            UUID reminderId,
            NotificationType notificationType,
            ReminderNotificationStage reminderStage
    );

    boolean existsByUser_UserIdAndProduct_ProductIdAndNotificationTypeAndReferenceId(
            UUID userId,
            UUID productId,
            NotificationType notificationType,
            UUID referenceId
    );

    long countByUser_UserIdAndIsReadFalse(UUID userId);

    Optional<NotificationEntity> findByNotificationIdAndUser_UserId(
            UUID notificationId,
            UUID userId
    );

    Optional<NotificationEntity> findByUser_UserIdAndReferenceTypeAndReferenceId(
            UUID userId,
            String referenceType,
            UUID referenceId
    );

    List<NotificationEntity> findByUser_UserIdAndIsReadFalse(UUID userId);

    List<NotificationEntity> findByUser_UserIdAndIsReadFalseAndNotificationTypeNot(
            UUID userId,
            NotificationType notificationType
    );

    void deleteByReminder_ReminderId(UUID reminderId);

    void deleteByProduct_ProductId(UUID productId);
}
