package com.instaloan.backend.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.instaloan.backend.entity.User;

public interface UserRepository extends MongoRepository<User, String> {

	Optional<User> findByEmail(String email);

	List<User> findAllByEmail(String email);

	boolean existsByEmail(String email);
}
