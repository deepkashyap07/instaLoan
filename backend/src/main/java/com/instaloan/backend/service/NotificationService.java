package com.instaloan.backend.service;

import java.time.Instant;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.instaloan.backend.dto.NotificationResponse;
import com.instaloan.backend.dto.NotificationSummaryResponse;
import com.instaloan.backend.entity.Notification;
import com.instaloan.backend.repository.NotificationRepository;

@Service
public class NotificationService {

	private final NotificationRepository notificationRepository;

	public NotificationService(NotificationRepository notificationRepository) {
		this.notificationRepository = notificationRepository;
	}

	public void create(String userId, String loanApplicationId, String title, String message) {
		notificationRepository.save(Notification.builder()
				.userId(userId)
				.loanApplicationId(loanApplicationId)
				.title(title)
				.message(message)
				.read(false)
				.createdAt(Instant.now())
				.build());
	}

	public List<NotificationResponse> getMyNotifications(String userId) {
		return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public NotificationSummaryResponse getSummary(String userId) {
		return new NotificationSummaryResponse(notificationRepository.countByUserIdAndReadFalse(userId));
	}

	public NotificationResponse markRead(String id, String userId) {
		Notification notification = notificationRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Notification not found"));

		if (!notification.getUserId().equals(userId)) {
			throw new AccessDeniedException("You cannot update this notification");
		}

		notification.setRead(true);
		return toResponse(notificationRepository.save(notification));
	}

	public void markAllRead(String userId) {
		List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
		notifications.forEach(notification -> notification.setRead(true));
		notificationRepository.saveAll(notifications);
	}

	private NotificationResponse toResponse(Notification notification) {
		return new NotificationResponse(
				notification.getId(),
				notification.getLoanApplicationId(),
				notification.getTitle(),
				notification.getMessage(),
				notification.isRead(),
				notification.getCreatedAt());
	}
}
