package com.instaloan.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LoanApplicationRequest(
		@NotNull @DecimalMin("1.0") BigDecimal amount,
		@NotBlank String purpose,
		@NotNull @DecimalMin("1.0") BigDecimal monthlyIncome,
		@NotBlank String employmentType,
		@NotBlank @Pattern(regexp = "^[0-9]{10}$") String phoneNumber,
		@NotBlank @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$") String panNumber,
		@NotBlank @Pattern(regexp = "^[0-9]{4}$") String aadhaarLast4,
		@NotBlank String address,
		@NotNull @Min(300) @Max(900) Integer creditScore) {
}
