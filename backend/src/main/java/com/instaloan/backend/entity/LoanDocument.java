package com.instaloan.backend.entity;

import java.time.Instant;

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
@Document(collection = "loan_documents")
public class LoanDocument {

	@Id
	private String id;

	private String loanApplicationId;
	private String userId;
	private String documentType;
	private String originalFileName;
	private String storedFileName;
	private String contentType;
	private Long size;
	private Instant uploadedAt;
}
