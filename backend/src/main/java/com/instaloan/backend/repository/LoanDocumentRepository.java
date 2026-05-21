package com.instaloan.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.instaloan.backend.entity.LoanDocument;

public interface LoanDocumentRepository extends MongoRepository<LoanDocument, String> {

	List<LoanDocument> findByLoanApplicationId(String loanApplicationId);
}
