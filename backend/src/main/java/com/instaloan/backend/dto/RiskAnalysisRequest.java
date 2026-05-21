package com.instaloan.backend.dto;

import java.math.BigDecimal;

public record RiskAnalysisRequest(
		BigDecimal amount,
		BigDecimal monthlyIncome,
		String purpose,
		String employmentType,
		Integer creditScore) {
}
