package com.instaloan.backend.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.instaloan.backend.dto.LoanDocumentResponse;
import com.instaloan.backend.security.UserPrincipal;
import com.instaloan.backend.service.LoanDocumentService;

@RestController
@RequestMapping("/api/loans/{loanId}/documents")
public class LoanDocumentController {

	private final LoanDocumentService loanDocumentService;

	public LoanDocumentController(LoanDocumentService loanDocumentService) {
		this.loanDocumentService = loanDocumentService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public LoanDocumentResponse uploadDocument(
			@PathVariable String loanId,
			@AuthenticationPrincipal UserPrincipal user,
			@RequestParam String documentType,
			@RequestParam MultipartFile file) {
		return loanDocumentService.uploadDocument(loanId, user.getId(), documentType, file);
	}

	@GetMapping
	public List<LoanDocumentResponse> getDocuments(
			@PathVariable String loanId,
			@AuthenticationPrincipal UserPrincipal user) {
		return loanDocumentService.getDocuments(loanId, user.getId(), user.getRole());
	}

	@GetMapping("/{documentId}/download")
	public ResponseEntity<Resource> downloadDocument(
			@PathVariable String loanId,
			@PathVariable String documentId,
			@AuthenticationPrincipal UserPrincipal user) {
		Resource resource = loanDocumentService.downloadDocument(loanId, documentId, user.getId(), user.getRole());

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename(resource.getFilename()).build().toString())
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(resource);
	}
}
