package com.instaloan.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.instaloan.backend.dto.LoanDocumentResponse;
import com.instaloan.backend.entity.LoanApplication;
import com.instaloan.backend.entity.LoanDocument;
import com.instaloan.backend.entity.Role;
import com.instaloan.backend.repository.LoanApplicationRepository;
import com.instaloan.backend.repository.LoanDocumentRepository;

@Service
public class LoanDocumentService {

	private final LoanDocumentRepository loanDocumentRepository;
	private final LoanApplicationRepository loanApplicationRepository;
	private final Path uploadDirectory;

	public LoanDocumentService(
			LoanDocumentRepository loanDocumentRepository,
			LoanApplicationRepository loanApplicationRepository,
			@Value("${file.upload-dir}") String uploadDir) {
		this.loanDocumentRepository = loanDocumentRepository;
		this.loanApplicationRepository = loanApplicationRepository;
		this.uploadDirectory = Path.of(uploadDir).toAbsolutePath().normalize();
	}

	public LoanDocumentResponse uploadDocument(
			String loanApplicationId,
			String userId,
			String documentType,
			MultipartFile file) {
		if (file.isEmpty()) {
			throw new IllegalArgumentException("Document file is required");
		}

		LoanApplication loanApplication = findLoanForUser(loanApplicationId, userId);
		String originalFileName = StringUtils.cleanPath(file.getOriginalFilename() == null
				? "document"
				: file.getOriginalFilename());
		String storedFileName = UUID.randomUUID() + "-" + originalFileName;
		Path loanUploadDirectory = uploadDirectory.resolve(loanApplication.getId());

		try {
			Files.createDirectories(loanUploadDirectory);
			file.transferTo(loanUploadDirectory.resolve(storedFileName));
		} catch (IOException ex) {
			throw new IllegalStateException("Could not store document", ex);
		}

		LoanDocument document = LoanDocument.builder()
				.loanApplicationId(loanApplication.getId())
				.userId(userId)
				.documentType(documentType)
				.originalFileName(originalFileName)
				.storedFileName(storedFileName)
				.contentType(file.getContentType())
				.size(file.getSize())
				.uploadedAt(Instant.now())
				.build();

		return toResponse(loanDocumentRepository.save(document));
	}

	public List<LoanDocumentResponse> getDocuments(String loanApplicationId, String userId, Role role) {
		assertLoanAccess(loanApplicationId, userId, role);

		return loanDocumentRepository.findByLoanApplicationId(loanApplicationId)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public Resource downloadDocument(String loanApplicationId, String documentId, String userId, Role role) {
		assertLoanAccess(loanApplicationId, userId, role);

		LoanDocument document = loanDocumentRepository.findById(documentId)
				.orElseThrow(() -> new IllegalArgumentException("Document not found"));

		if (!document.getLoanApplicationId().equals(loanApplicationId)) {
			throw new AccessDeniedException("Document does not belong to this loan application");
		}

		try {
			Path filePath = uploadDirectory
					.resolve(document.getLoanApplicationId())
					.resolve(document.getStoredFileName())
					.normalize();
			Resource resource = new UrlResource(filePath.toUri());

			if (!resource.exists()) {
				throw new IllegalArgumentException("Document file not found");
			}

			return resource;
		} catch (IOException ex) {
			throw new IllegalStateException("Could not read document", ex);
		}
	}

	private LoanApplication findLoanForUser(String loanApplicationId, String userId) {
		LoanApplication loanApplication = loanApplicationRepository.findById(loanApplicationId)
				.orElseThrow(() -> new IllegalArgumentException("Loan application not found"));

		if (!loanApplication.getUserId().equals(userId)) {
			throw new AccessDeniedException("You cannot upload documents for this loan application");
		}

		return loanApplication;
	}

	private void assertLoanAccess(String loanApplicationId, String userId, Role role) {
		LoanApplication loanApplication = loanApplicationRepository.findById(loanApplicationId)
				.orElseThrow(() -> new IllegalArgumentException("Loan application not found"));

		if (role != Role.ADMIN && !loanApplication.getUserId().equals(userId)) {
			throw new AccessDeniedException("You cannot access documents for this loan application");
		}
	}

	private LoanDocumentResponse toResponse(LoanDocument document) {
		return new LoanDocumentResponse(
				document.getId(),
				document.getLoanApplicationId(),
				document.getDocumentType(),
				document.getOriginalFileName(),
				document.getContentType(),
				document.getSize(),
				document.getUploadedAt());
	}
}
