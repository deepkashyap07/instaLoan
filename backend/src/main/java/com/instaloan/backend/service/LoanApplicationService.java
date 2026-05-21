package com.instaloan.backend.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.instaloan.backend.dto.LoanApplicationRequest;
import com.instaloan.backend.dto.LoanApplicationResponse;
import com.instaloan.backend.dto.LoanDecisionRequest;
import com.instaloan.backend.dto.LoanTimelineEventResponse;
import com.instaloan.backend.dto.PageResponse;
import com.instaloan.backend.dto.RiskAnalysisResponse;
import com.instaloan.backend.entity.LoanApplication;
import com.instaloan.backend.entity.LoanStatus;
import com.instaloan.backend.entity.LoanTimelineEvent;
import com.instaloan.backend.entity.Role;
import com.instaloan.backend.repository.LoanApplicationRepository;

@Service
public class LoanApplicationService {

	private final LoanApplicationRepository loanApplicationRepository;
	private final AiRiskService aiRiskService;
	private final NotificationService notificationService;

	public LoanApplicationService(
			LoanApplicationRepository loanApplicationRepository,
			AiRiskService aiRiskService,
			NotificationService notificationService) {
		this.loanApplicationRepository = loanApplicationRepository;
		this.aiRiskService = aiRiskService;
		this.notificationService = notificationService;
	}

	public LoanApplicationResponse createLoan(String userId, LoanApplicationRequest request) {
		Instant now = Instant.now();
		RiskAnalysisResponse riskAnalysis = aiRiskService.analyzeRisk(request);

		LoanApplication loanApplication = LoanApplication.builder()
				.userId(userId)
				.amount(request.amount())
				.purpose(request.purpose())
				.monthlyIncome(request.monthlyIncome())
				.employmentType(request.employmentType())
				.phoneNumber(request.phoneNumber())
				.panNumber(request.panNumber())
				.aadhaarLast4(request.aadhaarLast4())
				.address(request.address())
				.creditScore(request.creditScore())
				.status(LoanStatus.UNDER_REVIEW)
				.riskScore(riskAnalysis.riskScore())
				.riskLevel(riskAnalysis.riskLevel())
				.aiRecommendation(riskAnalysis.recommendation())
				.riskFactors(riskAnalysis.riskFactors())
				.timeline(List.of(LoanTimelineEvent.builder()
						.status(LoanStatus.UNDER_REVIEW)
						.message("Application submitted and sent for review.")
						.actorRole(Role.USER.name())
						.createdAt(now)
						.build()))
				.createdAt(now)
				.updatedAt(now)
				.build();

		LoanApplication savedLoanApplication = loanApplicationRepository.save(loanApplication);
		notificationService.create(
				userId,
				savedLoanApplication.getId(),
				"Loan application submitted",
				"Your application for ₹" + request.amount() + " is under review.");
		return toResponse(savedLoanApplication);
	}

	public List<LoanApplicationResponse> getMyLoans(String userId) {
		return loanApplicationRepository.findByUserId(userId)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public LoanApplicationResponse getLoanById(String id, String userId, Role role) {
		LoanApplication loanApplication = findLoan(id);

		if (role != Role.ADMIN && !loanApplication.getUserId().equals(userId)) {
			throw new AccessDeniedException("You cannot view this loan application");
		}

		return toResponse(loanApplication);
	}

	public List<LoanApplicationResponse> getAllLoans() {
		return loanApplicationRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public PageResponse<LoanApplicationResponse> getAllLoans(int page, int size) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.max(1, Math.min(size, 50));
		PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "updatedAt"));
		Page<LoanApplication> loanPage = loanApplicationRepository.findAll(pageRequest);

		return new PageResponse<>(
				loanPage.getContent().stream().map(this::toResponse).toList(),
				loanPage.getNumber(),
				loanPage.getSize(),
				loanPage.getTotalElements(),
				loanPage.getTotalPages(),
				loanPage.isFirst(),
				loanPage.isLast());
	}

	public LoanApplicationResponse approveLoan(String id, LoanDecisionRequest request) {
		return updateDecision(id, LoanStatus.APPROVED, request.reason());
	}

	public LoanApplicationResponse rejectLoan(String id, LoanDecisionRequest request) {
		return updateDecision(id, LoanStatus.REJECTED, request.reason());
	}

	private LoanApplicationResponse updateDecision(String id, LoanStatus status, String reason) {
		LoanApplication loanApplication = findLoan(id);
		Instant now = Instant.now();
		loanApplication.setStatus(status);
		loanApplication.setDecisionReason(reason);
		loanApplication.setTimeline(appendTimelineEvent(
				loanApplication.getTimeline(),
				LoanTimelineEvent.builder()
						.status(status)
						.message(buildDecisionMessage(status, reason))
						.actorRole(Role.ADMIN.name())
						.createdAt(now)
						.build()));
		loanApplication.setUpdatedAt(now);
		LoanApplication savedLoanApplication = loanApplicationRepository.save(loanApplication);
		notificationService.create(
				savedLoanApplication.getUserId(),
				savedLoanApplication.getId(),
				"Loan application " + status.name().toLowerCase(),
				buildDecisionMessage(status, reason));
		return toResponse(savedLoanApplication);
	}

	private LoanApplication findLoan(String id) {
		return loanApplicationRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Loan application not found"));
	}

	private LoanApplicationResponse toResponse(LoanApplication loanApplication) {
		return new LoanApplicationResponse(
				loanApplication.getId(),
				loanApplication.getUserId(),
				loanApplication.getAmount(),
				loanApplication.getPurpose(),
				loanApplication.getMonthlyIncome(),
				loanApplication.getEmploymentType(),
				loanApplication.getPhoneNumber(),
				loanApplication.getPanNumber(),
				loanApplication.getAadhaarLast4(),
				loanApplication.getAddress(),
				loanApplication.getCreditScore(),
				loanApplication.getStatus(),
				loanApplication.getRiskScore(),
				loanApplication.getRiskLevel(),
				loanApplication.getAiRecommendation(),
				loanApplication.getRiskFactors(),
				loanApplication.getDecisionReason(),
				toTimelineResponse(loanApplication),
				loanApplication.getCreatedAt(),
				loanApplication.getUpdatedAt());
	}

	private List<LoanTimelineEvent> appendTimelineEvent(List<LoanTimelineEvent> existing, LoanTimelineEvent event) {
		List<LoanTimelineEvent> timeline = new ArrayList<>(existing == null ? List.of() : existing);
		timeline.add(event);
		return timeline;
	}

	private String buildDecisionMessage(LoanStatus status, String reason) {
		String action = status == LoanStatus.APPROVED ? "approved" : "rejected";

		if (reason == null || reason.isBlank()) {
			return "Application " + action + ".";
		}

		return "Application " + action + ": " + reason;
	}

	private List<LoanTimelineEventResponse> toTimelineResponse(LoanApplication loanApplication) {
		List<LoanTimelineEvent> timeline = loanApplication.getTimeline();

		if (timeline == null || timeline.isEmpty()) {
			return deriveTimeline(loanApplication);
		}

		return timeline.stream()
				.map(event -> new LoanTimelineEventResponse(
						event.getStatus(),
						event.getMessage(),
						event.getActorRole(),
						event.getCreatedAt()))
				.toList();
	}

	private List<LoanTimelineEventResponse> deriveTimeline(LoanApplication loanApplication) {
		List<LoanTimelineEventResponse> timeline = new ArrayList<>();
		timeline.add(new LoanTimelineEventResponse(
				LoanStatus.UNDER_REVIEW,
				"Application submitted and sent for review.",
				Role.USER.name(),
				loanApplication.getCreatedAt()));

		if (loanApplication.getStatus() == LoanStatus.APPROVED || loanApplication.getStatus() == LoanStatus.REJECTED) {
			timeline.add(new LoanTimelineEventResponse(
					loanApplication.getStatus(),
					buildDecisionMessage(loanApplication.getStatus(), loanApplication.getDecisionReason()),
					Role.ADMIN.name(),
					loanApplication.getUpdatedAt()));
		}

		return timeline;
	}
}
