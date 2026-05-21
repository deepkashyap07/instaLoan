package com.instaloan.backend.entity;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanTimelineEvent {

	private LoanStatus status;
	private String message;
	private String actorRole;
	private Instant createdAt;
}
