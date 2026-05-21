package com.instaloan.backend.dto;

import java.time.Instant;

public record LoanDocumentResponse(
		String id,
		String loanApplicationId,
		String documentType,
		String originalFileName,
		String contentType,
		Long size,
		Instant uploadedAt) {
}
