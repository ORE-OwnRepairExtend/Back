package com.ore.backend.notification.service;

import com.ore.backend.notification.entity.NotificationEntity;
import com.ore.backend.notification.entity.NotificationStatus;
import com.ore.backend.notification.entity.NotificationType;
import com.ore.backend.notification.entity.ReminderNotificationStage;
import com.ore.backend.notification.repository.NotificationRepository;
import com.ore.backend.product.entity.ProductEntity;
import com.ore.backend.repairReminder.entity.RepairReminderEntity;
import com.ore.backend.family.entity.FamilyInvitationEntity;
import com.ore.backend.family.entity.FamilyInvitationStatus;
import com.ore.backend.ownershipTransfer.entity.OwnershipTransferEntity;
import com.ore.backend.ownershipTransfer.entity.OwnershipTransferStatus;
import com.ore.backend.recall.entity.ProductRecallEntity;
import com.ore.backend.family.repository.FamilyMembershipRepository;
import com.ore.backend.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationCreateService {

    private final NotificationRepository notificationRepository;
    private final NotificationStatusCalculator statusCalculator;
    private final NotificationMessageCreator messageCreator;
    private final FamilyMembershipRepository familyMembershipRepository;

    // 보증기간 알림 생성
    @Transactional
    public void createWarrantyNotificationIfNeeded(ProductEntity product, long remainingDays) {
        NotificationStatus status = statusCalculator.calculate(remainingDays);

        if (status == NotificationStatus.NORMAL) {
            return;
        }

        // 동일 제품의 동일 보증 상태 알림 중복 생성 방지
        boolean alreadyExists = notificationRepository
                .existsByProduct_ProductIdAndNotificationTypeAndStatus(
                        product.getProductId(),
                        NotificationType.WARRANTY,
                        status
                );

        if (alreadyExists) {
            return;
        }

        String message = messageCreator.createWarrantyMessage(status, remainingDays);

        NotificationEntity notification = NotificationEntity.builder()
                .user(product.getUser())
                .product(product)
                .reminder(null)
                .notificationType(NotificationType.WARRANTY)
                .status(status)
                .message(message)
                .referenceType(null)
                .referenceId(null)
                .invitationStatus(null)
                .ownershipTransferStatus(null)
                .build();

        notificationRepository.save(notification);
    }

    // 수리 리마인더 알림 생성
    @Transactional
    public void createRepairReminderNotificationIfNeeded(
            RepairReminderEntity reminder,
            ReminderNotificationStage stage
    ) {
        // 동일 리마인더의 동일 단계 알림 중복 생성 방지
        boolean alreadyExists = notificationRepository
                .existsByReminder_ReminderIdAndNotificationTypeAndReminderStage(
                        reminder.getReminderId(),
                        NotificationType.REPAIR,
                        stage
                );

        if (alreadyExists) {
            return;
        }

        String message = messageCreator.createRepairReminderMessage(stage);

        NotificationEntity notification = NotificationEntity.builder()
                .user(reminder.getProduct().getUser())
                .product(reminder.getProduct())
                .reminder(reminder)
                .notificationType(NotificationType.REPAIR)
                .status(null)
                .reminderStage(stage)
                .message(message)
                .referenceType(null)
                .referenceId(null)
                .invitationStatus(null)
                .ownershipTransferStatus(null)
                .build();

        notificationRepository.save(notification);
    }

    @Transactional
    public void createFamilyInvitationNotification(FamilyInvitationEntity invitation) {
        NotificationEntity notification = NotificationEntity.builder()
                .user(invitation.getRecipientUser())
                .product(null)
                .reminder(null)
                .notificationType(NotificationType.FAMILY_INVITATION)
                .status(null)
                .reminderStage(null)
                .message(invitation.getRequesterUser().getName() + "님이 가족 초대를 보냈습니다.")
                .referenceType(FamilyInvitationEntity.NOTIFICATION_REFERENCE_TYPE)
                .referenceId(invitation.getFamilyInvitationId())
                .invitationStatus(FamilyInvitationStatus.PENDING)
                .ownershipTransferStatus(null)
                .build();

        notificationRepository.save(notification);
    }

    @Transactional
    public void createOwnershipTransferNotification(OwnershipTransferEntity transfer) {
        NotificationEntity notification = NotificationEntity.builder()
                .user(transfer.getRecipientUser())
                .product(transfer.getProduct())
                .reminder(null)
                .notificationType(NotificationType.OWNERSHIP_TRANSFER)
                .status(null)
                .reminderStage(null)
                .message(transfer.getRequesterUser().getName() + "님이 제품 소유권 이전을 요청했습니다.")
                .referenceType(OwnershipTransferEntity.NOTIFICATION_REFERENCE_TYPE)
                .referenceId(transfer.getTransferId())
                .invitationStatus(null)
                .ownershipTransferStatus(OwnershipTransferStatus.PENDING)
                .build();

        notificationRepository.save(notification);
    }

    @Transactional
    public void createRecallNotifications(ProductRecallEntity productRecall) {
        ProductEntity product = productRecall.getProduct();
        List<UserEntity> recipients = new java.util.ArrayList<>();
        recipients.add(product.getUser());
        familyMembershipRepository.findByUser_UserIdAndDeletedAtIsNullOrderByCreatedAtAsc(product.getUser().getUserId())
                .forEach(membership -> recipients.add(membership.getFamilyUser()));

        String productLabel = product.getNickname() == null || product.getNickname().isBlank()
                ? product.getName()
                : product.getNickname();

        for (UserEntity recipient : recipients) {
            boolean alreadyExists = notificationRepository
                    .existsByUser_UserIdAndProduct_ProductIdAndNotificationTypeAndReferenceId(
                            recipient.getUserId(),
                            product.getProductId(),
                            NotificationType.RECALL,
                            productRecall.getRecall().getRecallId()
                    );

            if (alreadyExists) {
                continue;
            }

            notificationRepository.save(NotificationEntity.builder()
                    .user(recipient)
                    .product(product)
                    .reminder(null)
                    .notificationType(NotificationType.RECALL)
                    .status(null)
                    .reminderStage(null)
                    .message(productLabel + "(" + product.getName() + ")에 대한 제품 리콜 안내가 있습니다.")
                    .referenceType("RECALL")
                    .referenceId(productRecall.getRecall().getRecallId())
                    .invitationStatus(null)
                    .ownershipTransferStatus(null)
                    .build());
        }
    }
}
