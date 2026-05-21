package com.instaloan.backend.dto;

import java.time.Instant;

public record NotificationResponse(
		String id,
		String loanApplicationId,
		String title,
		String message,
		boolean read,
		Instant createdAt) {
}
