package com.instaloan.backend.dto;

import java.time.Instant;

import com.instaloan.backend.entity.LoanStatus;

public record LoanTimelineEventResponse(
		LoanStatus status,
		String message,
		String actorRole,
		Instant createdAt) {
}
