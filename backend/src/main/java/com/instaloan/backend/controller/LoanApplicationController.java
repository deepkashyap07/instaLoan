package com.instaloan.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.instaloan.backend.dto.LoanApplicationRequest;
import com.instaloan.backend.dto.LoanApplicationResponse;
import com.instaloan.backend.dto.LoanDecisionRequest;
import com.instaloan.backend.dto.PageResponse;
import com.instaloan.backend.security.UserPrincipal;
import com.instaloan.backend.service.LoanApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class LoanApplicationController {

	private final LoanApplicationService loanApplicationService;

	public LoanApplicationController(LoanApplicationService loanApplicationService) {
		this.loanApplicationService = loanApplicationService;
	}

	@PostMapping("/loans")
	@ResponseStatus(HttpStatus.CREATED)
	public LoanApplicationResponse createLoan(
			@AuthenticationPrincipal UserPrincipal user,
			@Valid @RequestBody LoanApplicationRequest request) {
		return loanApplicationService.createLoan(user.getId(), request);
	}

	@GetMapping("/loans/my")
	public List<LoanApplicationResponse> getMyLoans(@AuthenticationPrincipal UserPrincipal user) {
		return loanApplicationService.getMyLoans(user.getId());
	}

	@GetMapping("/loans/{id}")
	public LoanApplicationResponse getLoanById(
			@PathVariable String id,
			@AuthenticationPrincipal UserPrincipal user) {
		return loanApplicationService.getLoanById(id, user.getId(), user.getRole());
	}

	@GetMapping("/admin/loans")
	@PreAuthorize("hasRole('ADMIN')")
	public PageResponse<LoanApplicationResponse> getAllLoans(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return loanApplicationService.getAllLoans(page, size);
	}

	@PatchMapping("/admin/loans/{id}/approve")
	@PreAuthorize("hasRole('ADMIN')")
	public LoanApplicationResponse approveLoan(
			@PathVariable String id,
			@RequestBody LoanDecisionRequest request) {
		return loanApplicationService.approveLoan(id, request);
	}

	@PatchMapping("/admin/loans/{id}/reject")
	@PreAuthorize("hasRole('ADMIN')")
	public LoanApplicationResponse rejectLoan(
			@PathVariable String id,
			@RequestBody LoanDecisionRequest request) {
		return loanApplicationService.rejectLoan(id, request);
	}
}
