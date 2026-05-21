package com.instaloan.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.instaloan.backend.entity.Notification;

public interface NotificationRepository extends MongoRepository<Notification, String> {

	List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);

	long countByUserIdAndReadFalse(String userId);
}
