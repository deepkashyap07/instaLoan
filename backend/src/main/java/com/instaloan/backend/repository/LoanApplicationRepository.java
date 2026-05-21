package com.instaloan.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.instaloan.backend.entity.LoanApplication;
import com.instaloan.backend.entity.LoanStatus;

public interface LoanApplicationRepository extends MongoRepository<LoanApplication, String> {

	List<LoanApplication> findByUserId(String userId);

	List<LoanApplication> findByStatus(LoanStatus status);
}
