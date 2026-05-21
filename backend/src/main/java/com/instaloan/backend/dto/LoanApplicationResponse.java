package com.instaloan.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.instaloan.backend.entity.LoanStatus;

public record LoanApplicationResponse(
		String id,
		String userId,
		BigDecimal amount,
		String purpose,
		BigDecimal monthlyIncome,
		String employmentType,
		String phoneNumber,
		String panNumber,
		String aadhaarLast4,
		String address,
		Integer creditScore,
		LoanStatus status,
	Integer riskScore,
	String riskLevel,
	String aiRecommendation,
	List<String> riskFactors,
	String decisionReason,
		List<LoanTimelineEventResponse> timeline,
		Instant createdAt,
		Instant updatedAt) {
}
