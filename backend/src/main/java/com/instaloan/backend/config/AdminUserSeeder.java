package com.instaloan.backend.config;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.instaloan.backend.entity.Role;
import com.instaloan.backend.entity.User;
import com.instaloan.backend.repository.UserRepository;

@Component
public class AdminUserSeeder implements CommandLineRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String adminName;
	private final String adminEmail;
	private final String adminPassword;

	public AdminUserSeeder(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${admin.name}") String adminName,
			@Value("${admin.email}") String adminEmail,
			@Value("${admin.password}") String adminPassword) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminName = adminName;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
	}

	@Override
	public void run(String... args) {
		List<User> adminUsers = userRepository.findAllByEmail(adminEmail);

		if (adminUsers.isEmpty()) {
			createAdmin();
			return;
		}

		adminUsers.sort(Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())));
		User admin = adminUsers.get(0);
		promoteToAdmin(admin);

		if (adminUsers.size() > 1) {
			userRepository.deleteAll(adminUsers.subList(1, adminUsers.size()));
		}
	}

	private void promoteToAdmin(User user) {
		if (user.getRole() != Role.ADMIN) {
			user.setRole(Role.ADMIN);
			userRepository.save(user);
		}
	}

	private void createAdmin() {
		User admin = User.builder()
				.name(adminName)
				.email(adminEmail)
				.password(passwordEncoder.encode(adminPassword))
				.role(Role.ADMIN)
				.createdAt(Instant.now())
				.build();

		userRepository.save(admin);
	}
}
