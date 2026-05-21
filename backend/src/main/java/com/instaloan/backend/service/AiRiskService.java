package com.instaloan.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.instaloan.backend.dto.LoanApplicationRequest;
import com.instaloan.backend.dto.RiskAnalysisRequest;
import com.instaloan.backend.dto.RiskAnalysisResponse;

@Service
public class AiRiskService {

	private final RestClient restClient;

	public AiRiskService(
			RestClient.Builder restClientBuilder,
			@Value("${ai.service.url}") String aiServiceUrl) {
		this.restClient = restClientBuilder
				.baseUrl(aiServiceUrl)
				.build();
	}

	public RiskAnalysisResponse analyzeRisk(LoanApplicationRequest request) {
		RiskAnalysisRequest riskRequest = new RiskAnalysisRequest(
				request.amount(),
				request.monthlyIncome(),
				request.purpose(),
				request.employmentType(),
				request.creditScore());

		return restClient.post()
				.uri("/api/risk/analyze")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.body(riskRequest)
				.retrieve()
				.body(RiskAnalysisResponse.class);
	}
}
