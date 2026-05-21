package com.instaloan.backend.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.instaloan.backend.dto.NotificationResponse;
import com.instaloan.backend.dto.NotificationSummaryResponse;
import com.instaloan.backend.security.UserPrincipal;
import com.instaloan.backend.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@GetMapping
	public List<NotificationResponse> getMyNotifications(@AuthenticationPrincipal UserPrincipal user) {
		return notificationService.getMyNotifications(user.getId());
	}

	@GetMapping("/summary")
	public NotificationSummaryResponse getSummary(@AuthenticationPrincipal UserPrincipal user) {
		return notificationService.getSummary(user.getId());
	}

	@PatchMapping("/{id}/read")
	public NotificationResponse markRead(
			@PathVariable String id,
			@AuthenticationPrincipal UserPrincipal user) {
		return notificationService.markRead(id, user.getId());
	}

	@PatchMapping("/read-all")
	public void markAllRead(@AuthenticationPrincipal UserPrincipal user) {
		notificationService.markAllRead(user.getId());
	}
}
