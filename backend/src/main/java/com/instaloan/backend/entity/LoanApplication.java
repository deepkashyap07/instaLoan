package com.instaloan.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "loan_applications")
public class LoanApplication {

	@Id
	private String id;

	private String userId;
	private BigDecimal amount;
	private String purpose;
	private BigDecimal monthlyIncome;
	private String employmentType;
	private String phoneNumber;
	private String panNumber;
	private String aadhaarLast4;
	private String address;
	private Integer creditScore;
	private LoanStatus status;
	private Integer riskScore;
	private String riskLevel;
	private String aiRecommendation;
	private List<String> riskFactors;
	private String decisionReason;
	private List<LoanTimelineEvent> timeline;
	private Instant createdAt;
	private Instant updatedAt;
}
