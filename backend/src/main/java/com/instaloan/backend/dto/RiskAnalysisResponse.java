package com.instaloan.backend.dto;

import java.util.List;

public record RiskAnalysisResponse(
		Integer riskScore,
		String riskLevel,
		String recommendation,
		List<String> riskFactors) {
}
